package com.grgbanking.wangdao.service.kb.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Maps;
import com.grgbanking.wangdao.base.config.AppProperties;
import com.grgbanking.wangdao.base.security.AuthenticationContextHolder;
import com.grgbanking.wangdao.domain.model.KbNode;
import com.grgbanking.wangdao.domain.param.enums.KbIndexStatusEnum;
import com.grgbanking.wangdao.domain.param.file.FileUploadResult;
import com.grgbanking.wangdao.domain.param.file.GetFileInfoDetailResponse;
import com.grgbanking.wangdao.domain.param.kb.KbFileUploadReq;
import com.grgbanking.wangdao.domain.param.kb.KbFolderCreateReq;
import com.grgbanking.wangdao.domain.param.kb.KbNodeListReq;
import com.grgbanking.wangdao.domain.param.kb.KbNodeResp;
import com.grgbanking.wangdao.domain.param.kb.KbNodeStatsDTO;
import com.grgbanking.wangdao.domain.param.kb.KbRetrieveReq;
import com.grgbanking.wangdao.domain.param.kb.KbRetrieveResp;
import com.grgbanking.wangdao.mapper.KbNodeMapper;
import com.grgbanking.wangdao.service.kb.DifyKnowledgeClient;
import com.grgbanking.wangdao.service.kb.IKbNodeService;
import com.grgbanking.wangdao.service.kb.KbLocalIndexService;
import com.grgbanking.wangdao.service.system.ISysFileInfoService;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 知识库 Service实现
 *
 * @author wuzefan
 * @date 2026-09-08
 */
@Slf4j
@Service
public class KbNodeServiceImpl extends ServiceImpl<KbNodeMapper, KbNode> implements IKbNodeService {

    private static final String BIAS = "/";
    private static final String COMMA = ",";
    /** 根节点 */
    private static final long ROOT = -1;
    private static final Integer NODE_TYPE_FOLDER = 1;
    private static final Integer NODE_TYPE_FILE = 2;
    /** 解析中超时时间（分钟） */
    private static final long INDEX_TIMEOUT_MINUTES = 60;

    @Resource
    private ISysFileInfoService fileInfoService;
    @Resource
    private DifyKnowledgeClient difyClient;
    @Resource
    private AppProperties appProperties;
    @Resource
    private KbLocalIndexService localIndexService;

    @Override
    public List<KbNodeResp> getList(KbNodeListReq req) {
        // 个人版没有 Dify/Milvus：上传文件已落本地，历史等待/失败状态直接恢复为“已完成”，供本地预览。
        this.normalizePersonalLocalStatuses();
        Long userId = AuthenticationContextHolder.getUserId();
        if (ObjectUtil.equal(ROOT, req.getParentId()) && StrUtil.isNotBlank(req.getFileName())) {
            req.setParentId(null);
        }
        List<KbNodeResp> list = baseMapper.selectNodeList(userId, req);
        if (CollectionUtil.isEmpty(list)) {
            return Lists.newArrayList();
        }
        list.forEach(item -> item.setIndexStatusText(KbIndexStatusEnum.textOf(item.getIndexStatus())));
        this.handleFolderStats(list);
        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createFolder(KbFolderCreateReq req) {
        String folderName = req.getFolderName();
        Assert.notBlank(folderName, "文件夹名称不能为空");
        Assert.isFalse(folderName.contains(BIAS), "文件夹名称不能包含斜线(/)");

        Long parentId = Objects.isNull(req.getParentId()) ? ROOT : req.getParentId();
        KbNode parent = null;
        if (ObjectUtil.notEqual(ROOT, parentId)) {
            parent = this.getById(parentId);
            Assert.notNull(parent, "参数parentId对应的父文件夹不存在");
        }

        Long userId = AuthenticationContextHolder.getUserId();
        long count = baseMapper.countByNameAndParentId(parentId, folderName, NODE_TYPE_FOLDER, userId);
        Assert.isFalse(count > 0, "当前文件夹已存在，不能重复新增");

        KbNode folder = new KbNode();
        folder.setParentId(parentId);
        folder.setNodeName(folderName);
        folder.setNodeType(NODE_TYPE_FOLDER);
        folder.setPath(Objects.nonNull(parent) ? parent.getPath() + BIAS + folderName : BIAS + folderName);
        this.save(folder);
        this.update(Wrappers.<KbNode>lambdaUpdate()
                .eq(KbNode::getId, folder.getId())
                .set(KbNode::getParentFolderIds, this.buildParentFolderIds(parent, folder.getId())));
    }

    @Override
    @SneakyThrows
    @Transactional(rollbackFor = Exception.class)
    public void upload(KbFileUploadReq req) {
        if (isPersonalMode()) {
            Assert.isTrue(localIndexService.isEmbeddingConfigured(),
                    "请先在“模型设置 → Embedding 模型”中启用 Embedding 配置，否则知识库上传后无法检索");
        }
        Long folderId = req.getFolderId();
        Long userId = AuthenticationContextHolder.getUserId();
        String parentPath = "";
        if (Objects.nonNull(folderId) && ObjectUtil.notEqual(folderId, ROOT)) {
            KbNode parent = this.getById(folderId);
            Assert.notNull(parent, "folderId参数无对应文件夹数据");
            parentPath = parent.getPath();
        }

        // 上传文件夹时先创建顶层文件夹
        if (StrUtil.isNotBlank(req.getFolderName())) {
            String folderName = req.getFolderName();
            Assert.isFalse(folderName.contains(BIAS), "文件夹名称不能包含斜线(/)");
            long count = baseMapper.countByNameAndParentId(folderId, folderName, NODE_TYPE_FOLDER, userId);
            Assert.isFalse(count > 0, "当前文件夹已存在，不能重复新增");

            KbNode parent = Objects.nonNull(folderId) && ObjectUtil.notEqual(folderId, ROOT) ? this.getById(folderId) : null;
            KbNode folder = new KbNode();
            folder.setParentId(Objects.isNull(folderId) ? ROOT : folderId);
            folder.setNodeName(folderName);
            folder.setNodeType(NODE_TYPE_FOLDER);
            folder.setPath(parentPath + BIAS + folderName);
            this.save(folder);
            this.update(Wrappers.<KbNode>lambdaUpdate()
                    .eq(KbNode::getId, folder.getId())
                    .set(KbNode::getParentFolderIds, this.buildParentFolderIds(parent, folder.getId())));
            parentPath = folder.getPath();
            folderId = folder.getId();
        }

        MultipartFile[] files = req.getFiles();
        Assert.notEmpty(files, "无上传文件信息");

        Map<String, Long> folderPathAndId = new HashMap<>();
        String topFolderName = req.getFolderName();
        for (MultipartFile file : files) {
            String oriFileName = file.getOriginalFilename();
            // 前端上传文件夹时，相对路径已包含顶层文件夹名；顶层文件夹上面已创建，需去除首段避免路径重复
            if (StrUtil.isNotBlank(topFolderName) && StrUtil.isNotEmpty(oriFileName) && oriFileName.contains(BIAS)) {
                String firstSegment = oriFileName.substring(0, oriFileName.indexOf(BIAS));
                if (firstSegment.equals(topFolderName)) {
                    oriFileName = oriFileName.substring(oriFileName.indexOf(BIAS) + 1);
                }
            }
            if (StrUtil.isNotEmpty(oriFileName) && oriFileName.contains(BIAS)) {
                // 上传文件夹：文件名为相对路径形式
                Long folderParentId = doHandleForUploadFolder(folderId, oriFileName, folderPathAndId, parentPath);
                String fileName = oriFileName.substring(oriFileName.lastIndexOf(BIAS) + 1);
                doCreateFile(folderParentId, fileName, file);
            } else {
                doCreateFile(folderId, oriFileName, file);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void del(List<Long> ids) {
        Assert.notEmpty(ids, "删除ID不能为空");
        Long userId = AuthenticationContextHolder.getUserId();
        List<Long> allIds = new ArrayList<>();
        this.collectDeleteIds(ids, userId, allIds);

        List<KbNode> files = this.list(Wrappers.<KbNode>lambdaQuery()
                .in(KbNode::getId, allIds)
                .eq(KbNode::getNodeType, NODE_TYPE_FILE));
        if (isPersonalMode() && CollectionUtil.isNotEmpty(files)) {
            localIndexService.deleteByNodeIds(files.stream().map(KbNode::getId).collect(Collectors.toList()));
        }
        for (KbNode fileNode : files) {
            if (StrUtil.isNotBlank(fileNode.getDatasetId()) && StrUtil.isNotBlank(fileNode.getDifyDocId())) {
                try {
                    difyClient.deleteDocument(fileNode.getDatasetId(), fileNode.getDifyDocId());
                } catch (Exception e) {
                    log.error("[知识库] 删除Dify文档失败：{}", fileNode.getDifyDocId(), e);
                }
            }
            if (Objects.nonNull(fileNode.getFileId())) {
                try {
                    fileInfoService.deleteFileById(fileNode.getFileId());
                } catch (Exception e) {
                    log.error("[知识库] 删除MinIO文件失败：{}", fileNode.getFileId(), e);
                }
            }
        }
        this.removeByIds(allIds);
    }

    @Override
    public KbRetrieveResp retrieve(KbRetrieveReq req) {
        Long userId = AuthenticationContextHolder.getUserId();
        List<KbNode> selected = this.list(Wrappers.<KbNode>lambdaQuery()
                .in(KbNode::getId, req.getNodeIds())
                .eq(KbNode::getCreateId, userId));
        Assert.notEmpty(selected, "所选节点无有效数据");

        // 选定节点展开为文件节点（文件夹取其下全部文件）
        Map<Long, KbNode> fileMap = new LinkedHashMap<>();
        selected.stream()
                .filter(node -> NODE_TYPE_FILE.equals(node.getNodeType()))
                .forEach(node -> fileMap.put(node.getId(), node));

        List<String> folderPaths = selected.stream()
                .filter(node -> NODE_TYPE_FOLDER.equals(node.getNodeType()))
                .map(node -> node.getPath() + BIAS)
                .collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(folderPaths)) {
            List<KbNode> folderFiles = this.list(Wrappers.<KbNode>lambdaQuery()
                    .eq(KbNode::getCreateId, userId)
                    .eq(KbNode::getNodeType, NODE_TYPE_FILE)
                    .and(wrapper -> folderPaths.forEach(path -> wrapper.or().likeRight(KbNode::getPath, path))));
            folderFiles.forEach(node -> fileMap.put(node.getId(), node));
        }

        if (isPersonalMode()) {
            // 个人版：只使用本地向量索引，不再依赖 Dify/Milvus
            List<Long> localNodeIds = fileMap.values().stream()
                    .filter(node -> KbIndexStatusEnum.COMPLETED.equalsValue(node.getIndexStatus()))
                    .map(KbNode::getId)
                    .collect(Collectors.toList());
            Assert.notEmpty(localNodeIds, "所选节点下无已完成索引的文件，暂时无法用于文章生成");
            int topK = Objects.isNull(req.getTopK()) ? 5 : Math.max(1, req.getTopK());
            List<KbLocalIndexService.SearchHit> hits = localIndexService.search(localNodeIds, req.getQuery(), topK);
            Assert.notEmpty(hits, "所选文件没有可检索的本地索引，请重新上传或重新建立索引");
            KbRetrieveResp localResult = new KbRetrieveResp();
            List<KbRetrieveResp.KbRetrieveRecord> localRecords = new ArrayList<>(hits.size());
            for (KbLocalIndexService.SearchHit hit : hits) {
                KbRetrieveResp.KbRetrieveRecord item = new KbRetrieveResp.KbRetrieveRecord();
                item.setContent(hit.getContent());
                item.setScore(hit.getScore());
                item.setNodeId(hit.getNodeId());
                item.setFileId(hit.getFileId());
                item.setFileName(hit.getFileName());
                localRecords.add(item);
            }
            localResult.setRecords(localRecords);
            return localResult;
        }

        // 仅已完成索引的文件参与检索
        List<KbNode> available = fileMap.values().stream()
                .filter(node -> KbIndexStatusEnum.COMPLETED.equalsValue(node.getIndexStatus()))
                .filter(node -> StrUtil.isNotBlank(node.getDifyDocId()))
                .collect(Collectors.toList());
        Assert.notEmpty(available, "所选节点下无已完成索引的文件，无法检索");

        Map<String, KbNode> nodeByDocId = available.stream()
                .collect(Collectors.toMap(KbNode::getDifyDocId, Function.identity(), (a, b) -> a));

        JSONArray conditionValues = new JSONArray();
        available.forEach(node -> conditionValues.add(String.valueOf(node.getId())));

        JSONObject condition = new JSONObject();
        condition.put("name", DifyKnowledgeClient.METADATA_FIELD_NAME);
        condition.put("comparison_operator", "in");
        condition.put("value", conditionValues);

        JSONArray conditions = new JSONArray();
        conditions.add(condition);

        JSONObject filtering = new JSONObject();
        filtering.put("logical_operator", "or");
        filtering.put("conditions", conditions);

        JSONObject retrievalModel = new JSONObject();
        retrievalModel.put("search_method", "semantic_search");
        retrievalModel.put("reranking_enable", false);
        retrievalModel.put("top_k", Objects.isNull(req.getTopK()) ? 5 : req.getTopK());
        retrievalModel.put("score_threshold_enabled", false);
        retrievalModel.put("metadata_filtering_conditions", filtering);

        JSONObject body = new JSONObject();
        body.put("query", req.getQuery());
        body.put("retrieval_model", retrievalModel);

        JSONObject resp = difyClient.retrieve(difyClient.getDatasetId(), body);

        KbRetrieveResp result = new KbRetrieveResp();
        List<KbRetrieveResp.KbRetrieveRecord> records = new ArrayList<>();
        JSONArray recordArr = resp.getJSONArray("records");
        if (Objects.nonNull(recordArr)) {
            for (int i = 0; i < recordArr.size(); i++) {
                JSONObject record = recordArr.getJSONObject(i);
                JSONObject segment = record.getJSONObject("segment");
                if (Objects.isNull(segment)) {
                    continue;
                }
                KbRetrieveResp.KbRetrieveRecord item = new KbRetrieveResp.KbRetrieveRecord();
                item.setContent(segment.getString("content"));
                item.setScore(record.getDouble("score"));
                KbNode node = nodeByDocId.get(segment.getString("document_id"));
                if (Objects.nonNull(node)) {
                    item.setNodeId(node.getId());
                    item.setFileId(node.getFileId());
                    item.setFileName(node.getNodeName());
                } else {
                    JSONObject document = segment.getJSONObject("document");
                    if (Objects.nonNull(document)) {
                        item.setFileName(document.getString("name"));
                    }
                }
                records.add(item);
            }
        }
        result.setRecords(records);
        return result;
    }

    @Override
    public GetFileInfoDetailResponse preview(Long id) {
        KbNode node = this.getById(id);
        Assert.notNull(node, "节点不存在");
        Assert.isTrue(NODE_TYPE_FILE.equals(node.getNodeType()), "文件夹不支持预览");
        Assert.notNull(node.getFileId(), "文件记录不存在");
        // 个人版本地文件即使索引失败也允许预览原文件；企业版仍要求 Dify 解析完成
        if (!isPersonalMode()) {
            Assert.isTrue(KbIndexStatusEnum.COMPLETED.equalsValue(node.getIndexStatus()), "文件未完成解析，无法查看");
        }
        return fileInfoService.getFileById(node.getFileId());
    }

    @Override
    public int reindexLocal() {
        Assert.isTrue(isPersonalMode(), "企业版知识库由 Dify 建立索引，无需执行本地重建");
        Assert.isTrue(localIndexService.isEmbeddingConfigured(),
                "请先在“模型设置 → Embedding 模型”中启用 Embedding 配置");
        List<KbNode> files = this.list(Wrappers.<KbNode>lambdaQuery()
                .eq(KbNode::getNodeType, NODE_TYPE_FILE)
                .isNotNull(KbNode::getFileId));
        int submitted = 0;
        for (KbNode node : files) {
            try {
                ResponseEntity<byte[]> response = fileInfoService.getFileByteArrayById(node.getFileId());
                byte[] content = response == null ? null : response.getBody();
                Assert.notNull(content, "读取文件内容失败");
                this.update(Wrappers.<KbNode>lambdaUpdate()
                        .eq(KbNode::getId, node.getId())
                        .set(KbNode::getIndexStatus, KbIndexStatusEnum.PARSING.getStatus())
                        .set(KbNode::getCompletedSegments, 0)
                        .set(KbNode::getTotalSegments, 0)
                        .set(KbNode::getErrorMsg, null)
                        .set(KbNode::getUpdateTime, LocalDateTime.now()));
                this.indexLocalAsync(node.getId(), node.getFileId(), node.getNodeName(), content);
                submitted++;
            } catch (Exception e) {
                log.error("[知识库] 提交本地重建索引失败，nodeId={}", node.getId(), e);
                this.update(Wrappers.<KbNode>lambdaUpdate()
                        .eq(KbNode::getId, node.getId())
                        .set(KbNode::getIndexStatus, KbIndexStatusEnum.FAILED.getStatus())
                        .set(KbNode::getCompletedSegments, 0)
                        .set(KbNode::getTotalSegments, 0)
                        .set(KbNode::getErrorMsg, StrUtil.sub(e.getMessage(), 0, 900))
                        .set(KbNode::getUpdateTime, LocalDateTime.now()));
            }
        }
        return submitted;
    }

    @Override
    @Scheduled(fixedRate = 15000)
    public void syncIndexStatus() {
        if (appProperties != null && appProperties.personalMode()) {
            this.normalizePersonalLocalStatuses();
            return;
        }
        List<KbNode> list = this.list(Wrappers.<KbNode>lambdaQuery()
                .in(KbNode::getIndexStatus, KbIndexStatusEnum.WAITING.getStatus(), KbIndexStatusEnum.PARSING.getStatus())
                .isNotNull(KbNode::getDifyBatch));
        if (CollectionUtil.isEmpty(list)) {
            return;
        }

        Map<String, List<KbNode>> batchMap = list.stream()
                .collect(Collectors.groupingBy(node -> node.getDatasetId() + "|" + node.getDifyBatch()));
        LocalDateTime now = LocalDateTime.now();

        batchMap.forEach((key, nodes) -> {
            String[] parts = key.split("\\|");
            Map<String, JSONObject> statusMap = new HashMap<>();
            try {
                statusMap = difyClient.getIndexingStatus(parts[0], parts[1]).stream()
                        .collect(Collectors.toMap(item -> item.getString("id"), item -> item, (a, b) -> b));
            } catch (Exception e) {
                log.error("[知识库] 查询索引状态失败：{}", key, e);
            }

            for (KbNode node : nodes) {
                try {
                    JSONObject status = statusMap.get(node.getDifyDocId());
                    Integer indexStatus = node.getIndexStatus();
                    Integer completedSegments = node.getCompletedSegments();
                    Integer totalSegments = node.getTotalSegments();
                    String errorMsg = node.getErrorMsg();

                    if (Objects.nonNull(status)) {
                        indexStatus = KbIndexStatusEnum.fromDifyStatus(status.getString("indexing_status")).getStatus();
                        completedSegments = status.getInteger("completed_segments");
                        totalSegments = status.getInteger("total_segments");
                        if (KbIndexStatusEnum.FAILED.equalsValue(indexStatus)) {
                            errorMsg = status.getString("error");
                        }
                    } else if (Duration.between(node.getCreateTime(), now).toMinutes() >= INDEX_TIMEOUT_MINUTES) {
                        indexStatus = KbIndexStatusEnum.FAILED.getStatus();
                        errorMsg = "索引等待超时";
                    } else {
                        continue;
                    }

                    this.update(Wrappers.<KbNode>lambdaUpdate()
                            .eq(KbNode::getId, node.getId())
                            .set(KbNode::getIndexStatus, indexStatus)
                            .set(KbNode::getCompletedSegments, completedSegments)
                            .set(KbNode::getTotalSegments, totalSegments)
                            .set(KbNode::getErrorMsg, errorMsg)
                            .set(KbNode::getUpdateTime, now));
                } catch (Exception e) {
                    log.error("[知识库] 更新索引状态失败：{}", node.getId(), e);
                }
            }
        });
    }

    /**
     * 处理文件夹路径，并返回最后一级文件夹id
     */
    @Transactional(rollbackFor = Exception.class)
    public Long doHandleForUploadFolder(final Long folderId, String oriFileName, Map<String, Long> folderPathAndId,
                                        String parentPath) {
        String path = oriFileName.substring(0, oriFileName.lastIndexOf(BIAS));
        String[] split = path.split(BIAS);

        String folderPath = parentPath;
        Long folderParentId = folderId;
        for (String folderName : split) {
            folderPath += (BIAS + folderName);
            Long fId = folderPathAndId.get(folderPath);
            if (fId == null) {
                Long userId = AuthenticationContextHolder.getUserId();
                long count = baseMapper.countByNameAndParentId(folderParentId, folderName, NODE_TYPE_FOLDER, userId);
                if (count == 0) {
                    KbNode parent = Objects.nonNull(folderParentId) && ObjectUtil.notEqual(ROOT, folderParentId)
                            ? this.getById(folderParentId) : null;
                    KbNode folder = new KbNode();
                    folder.setParentId(Objects.isNull(folderParentId) ? ROOT : folderParentId);
                    folder.setNodeName(folderName);
                    folder.setNodeType(NODE_TYPE_FOLDER);
                    folder.setPath(folderPath);
                    this.save(folder);
                    fId = folder.getId();
                    this.update(Wrappers.<KbNode>lambdaUpdate()
                            .eq(KbNode::getId, fId)
                            .set(KbNode::getParentFolderIds, this.buildParentFolderIds(parent, fId)));
                } else {
                    KbNode exist = this.getOne(Wrappers.<KbNode>lambdaQuery()
                            .eq(Objects.nonNull(folderParentId), KbNode::getParentId, folderParentId)
                            .eq(KbNode::getNodeName, folderName)
                            .eq(KbNode::getNodeType, NODE_TYPE_FOLDER)
                            .eq(KbNode::getCreateId, userId)
                            .last("limit 1"));
                    fId = exist.getId();
                }
                folderPathAndId.put(folderPath, fId);
            }
            folderParentId = fId;
        }
        return folderParentId;
    }

    /**
     * 执行上传文件，保存节点信息并异步推送Dify
     */
    @SneakyThrows
    private void doCreateFile(Long folderId, String oriFileName, MultipartFile file) {
        Long userId = AuthenticationContextHolder.getUserId();
        Long parentId = Objects.isNull(folderId) ? ROOT : folderId;

        // 同一层级目录下禁止同名文件（扩展名不同视为不同文件）；不同层级允许同名
        long sameNameCount = baseMapper.countByNameAndParentId(parentId, oriFileName, NODE_TYPE_FILE, userId);
        Assert.isTrue(sameNameCount == 0, "同一目录下已存在同名文件：" + oriFileName);

        byte[] content = IoUtil.readBytes(file.getInputStream());
        FileUploadResult fileUploadResult = fileInfoService.uploadFile(file);

        KbNode parent = null;
        String filePath = BIAS + oriFileName;
        if (Objects.nonNull(folderId) && ObjectUtil.notEqual(folderId, ROOT)) {
            parent = this.getById(folderId);
            if (Objects.nonNull(parent) && StrUtil.isNotBlank(parent.getPath())) {
                filePath = parent.getPath() + filePath;
            }
        }

        KbNode node = new KbNode();
        node.setParentId(parentId);
        node.setNodeName(oriFileName);
        node.setNodeType(NODE_TYPE_FILE);
        node.setFileId(fileUploadResult.getId());
        node.setNodeSize((long) content.length);
        node.setPath(filePath);
        boolean localMode = isPersonalMode();
        // 个人版：文件落本地后必须完成本地向量索引，才能被文章生成检索使用。
        node.setIndexStatus(localMode ? KbIndexStatusEnum.PARSING.getStatus() : KbIndexStatusEnum.WAITING.getStatus());
        node.setCompletedSegments(0);
        node.setTotalSegments(0);
        node.setErrorMsg(null);
        this.save(node);
        this.update(Wrappers.<KbNode>lambdaUpdate()
                .eq(KbNode::getId, node.getId())
                .set(KbNode::getParentFolderIds, this.buildParentFolderIds(parent, node.getId())));

        if (localMode) {
            this.indexLocalAsync(node.getId(), fileUploadResult.getId(), oriFileName, content);
        } else {
            // 推送Dify时使用带唯一后缀的文件名，避免Dify因同名而复用文档ID
            this.pushToDifyAsync(node.getId(), this.buildDifyFileName(node.getId(), oriFileName), content);
        }
    }

    /**
     * 个人版异步建立本地向量索引；索引完成前状态保持“解析中”。
     */
    private void indexLocalAsync(Long nodeId, Long fileId, String fileName, byte[] content) {
        ThreadUtil.execAsync(() -> {
            try {
                int total = localIndexService.index(nodeId, fileId, fileName, content);
                this.update(Wrappers.<KbNode>lambdaUpdate()
                        .eq(KbNode::getId, nodeId)
                        .set(KbNode::getIndexStatus, KbIndexStatusEnum.COMPLETED.getStatus())
                        .set(KbNode::getCompletedSegments, total)
                        .set(KbNode::getTotalSegments, total)
                        .set(KbNode::getErrorMsg, null)
                        .set(KbNode::getUpdateTime, LocalDateTime.now()));
                log.info("[知识库] 本地索引完成，nodeId={}，分段数={}", nodeId, total);
            } catch (Exception e) {
                log.error("[知识库] 本地索引失败，nodeId={}", nodeId, e);
                try {
                    localIndexService.deleteByNodeIds(List.of(nodeId));
                } catch (Exception ignored) {
                    // ignore
                }
                this.update(Wrappers.<KbNode>lambdaUpdate()
                        .eq(KbNode::getId, nodeId)
                        .set(KbNode::getIndexStatus, KbIndexStatusEnum.FAILED.getStatus())
                        .set(KbNode::getCompletedSegments, 0)
                        .set(KbNode::getTotalSegments, 0)
                        .set(KbNode::getErrorMsg, StrUtil.sub(e.getMessage(), 0, 900))
                        .set(KbNode::getUpdateTime, LocalDateTime.now()));
            }
        });
    }

    private volatile boolean personalLocalStatusNormalized = false;

    /**
     * 个人版没有 Dify/Milvus。启动后按本地向量索引的实际状态校准文件状态：
     * 有分段的文件才算“已完成”；没有分段的旧文件标记“未索引”，不能用于文章生成。
     */
    private void normalizePersonalLocalStatuses() {
        if (personalLocalStatusNormalized || !isPersonalMode()) {
            return;
        }
        personalLocalStatusNormalized = true;
        try {
            List<KbNode> files = this.list(Wrappers.<KbNode>lambdaQuery()
                    .eq(KbNode::getNodeType, NODE_TYPE_FILE));
            LocalDateTime now = LocalDateTime.now();
            int indexed = 0;
            int unindexed = 0;
            for (KbNode node : files) {
                int segments = localIndexService.chunkCount(node.getId());
                if (segments > 0) {
                    this.update(Wrappers.<KbNode>lambdaUpdate()
                            .eq(KbNode::getId, node.getId())
                            .set(KbNode::getIndexStatus, KbIndexStatusEnum.COMPLETED.getStatus())
                            .set(KbNode::getCompletedSegments, segments)
                            .set(KbNode::getTotalSegments, segments)
                            .set(KbNode::getErrorMsg, null)
                            .set(KbNode::getDatasetId, null)
                            .set(KbNode::getDifyDocId, null)
                            .set(KbNode::getDifyBatch, null));
                    indexed++;
                    continue;
                }
                boolean recentIndexing = (KbIndexStatusEnum.PARSING.equalsValue(node.getIndexStatus())
                        || KbIndexStatusEnum.WAITING.equalsValue(node.getIndexStatus()))
                        && node.getCreateTime() != null
                        && Duration.between(node.getCreateTime(), now).toMinutes() < 30;
                if (recentIndexing) {
                    continue;
                }
                this.update(Wrappers.<KbNode>lambdaUpdate()
                        .eq(KbNode::getId, node.getId())
                        .set(KbNode::getIndexStatus, KbIndexStatusEnum.UNINDEXED.getStatus())
                        .set(KbNode::getCompletedSegments, 0)
                        .set(KbNode::getTotalSegments, 0)
                        .set(KbNode::getErrorMsg, null)
                        .set(KbNode::getDatasetId, null)
                        .set(KbNode::getDifyDocId, null)
                        .set(KbNode::getDifyBatch, null));
                unindexed++;
            }
            log.info("[知识库] 个人版本地索引状态校准完成：已索引 {} 个，未索引 {} 个", indexed, unindexed);
        } catch (Exception e) {
            personalLocalStatusNormalized = false;
            log.warn("[知识库] 校准个人版本地索引状态失败：{}", e.getMessage());
        }
    }

    /**
     * 构造Dify文档名：在扩展名之前插入节点id后缀，保证Dify中文档名唯一，同时保留扩展名供Dify解析
     */
    private String buildDifyFileName(Long nodeId, String oriFileName) {
        String suffix = "_" + nodeId;
        int dotIdx = oriFileName.lastIndexOf('.');
        if (dotIdx > 0) {
            return oriFileName.substring(0, dotIdx) + suffix + oriFileName.substring(dotIdx);
        }
        return oriFileName + suffix;
    }

    /**
     * 异步推送Dify创建文档，并回写索引信息
     */
    private void pushToDifyAsync(Long nodeId, String fileName, byte[] content) {
        ThreadUtil.execAsync(() -> {
            Integer indexStatus = KbIndexStatusEnum.PARSING.getStatus();
            String errorMsg = null;
            String datasetId = null;
            String docId = null;
            String batch = null;
            try {
                datasetId = difyClient.getDatasetId();
                DifyKnowledgeClient.DifyDocCreateResult result = difyClient.createDocumentByFile(datasetId, fileName, content);
                docId = result.getDocId();
                batch = result.getBatch();
                // 写入本地节点id元数据，供按选定文件检索时过滤
                String fieldId = difyClient.ensureMetadataField(datasetId);
                difyClient.updateDocumentMetadata(datasetId, docId, fieldId, String.valueOf(nodeId));
            } catch (Exception e) {
                log.error("[知识库] Dify创建文档失败：{}", nodeId, e);
                indexStatus = KbIndexStatusEnum.FAILED.getStatus();
                errorMsg = StrUtil.sub(e.getMessage(), 0, 900);
            }
            this.update(Wrappers.<KbNode>lambdaUpdate()
                    .eq(KbNode::getId, nodeId)
                    .set(KbNode::getDatasetId, datasetId)
                    .set(KbNode::getDifyDocId, docId)
                    .set(KbNode::getDifyBatch, batch)
                    .set(KbNode::getIndexStatus, indexStatus)
                    .set(KbNode::getErrorMsg, errorMsg)
                    .set(KbNode::getUpdateTime, LocalDateTime.now()));
        });
    }

    /**
     * 递归收集待删除ID
     */
    private void collectDeleteIds(List<Long> ids, Long userId, List<Long> allIds) {
        allIds.addAll(ids);
        List<KbNode> children = this.list(Wrappers.<KbNode>lambdaQuery()
                .in(KbNode::getParentId, ids)
                .eq(KbNode::getCreateId, userId));
        if (CollectionUtil.isNotEmpty(children)) {
            this.collectDeleteIds(children.stream().map(KbNode::getId).collect(Collectors.toList()), userId, allIds);
        }
    }

    /**
     * 汇总文件夹下文件数量与大小
     */
    private void handleFolderStats(List<KbNodeResp> resultList) {
        Set<Long> idSet = resultList.stream()
                .filter(item -> NODE_TYPE_FOLDER.equals(item.getNodeType()))
                .map(KbNodeResp::getId)
                .collect(Collectors.toSet());
        if (CollectionUtil.isEmpty(idSet)) {
            return;
        }

        Map<Long, KbNodeStatsDTO> progressMap = Maps.newHashMap();
        try {
            progressMap.putAll(baseMapper.statsFolder(idSet).stream()
                    .collect(Collectors.toMap(KbNodeStatsDTO::getId, Function.identity())));
        } catch (Exception e) {
            log.error("[知识库] 列表查询文件夹统计失败：{}", idSet, e);
        }

        resultList.stream()
                .filter(item -> NODE_TYPE_FOLDER.equals(item.getNodeType()))
                .forEach(value -> {
                    KbNodeStatsDTO stats = progressMap.get(value.getId());
                    if (Objects.isNull(stats)) {
                        stats = new KbNodeStatsDTO(value.getId(), 0, 0, 0L);
                    }
                    value.setTotalCount(stats.getTotalCount());
                    value.setCompletedCount(stats.getCompletedCount());
                    value.setNodeSize(stats.getTotalSize());
                });
    }

    private boolean isPersonalMode() {
        return appProperties != null && appProperties.personalMode();
    }

    private String buildParentFolderIds(KbNode parent, Long id) {
        return Objects.nonNull(parent) ? parent.getParentFolderIds() + COMMA + id : String.valueOf(id);
    }
}