package com.grgbanking.wangdao.service.write.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.metadata.data.ReadCellData;
import com.alibaba.excel.read.listener.ReadListener;
import com.alibaba.excel.util.ConverterUtils;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.grgbanking.wangdao.base.config.ModelConfig;
import com.grgbanking.wangdao.base.constant.SysConfigEnum;
import com.grgbanking.wangdao.base.constant.WriteBizConstants;
import com.grgbanking.wangdao.base.exception.BaseException;
import com.grgbanking.wangdao.base.security.AuthenticationContextHolder;
import com.grgbanking.wangdao.domain.model.SentenceClassificationRel;
import com.grgbanking.wangdao.domain.model.UserFavorRel;
import com.grgbanking.wangdao.domain.model.WriteClassification;
import com.grgbanking.wangdao.domain.model.WriteSentence;
import com.grgbanking.wangdao.domain.param.model.GrgEmbeddingData;
import com.grgbanking.wangdao.domain.param.model.GrgEmbeddingResult;
import com.grgbanking.wangdao.domain.param.model.GrgRerankResult;
import com.grgbanking.wangdao.domain.param.write.calssification.WriteClassificationAddRequest;
import com.grgbanking.wangdao.domain.param.write.common.WriteDeleteRequest;
import com.grgbanking.wangdao.domain.param.write.sentence.*;
import com.grgbanking.wangdao.domain.param.write.*;
import com.grgbanking.wangdao.mapper.SysConfigMapper;
import com.grgbanking.wangdao.mapper.WriteSentenceMapper;
import com.grgbanking.wangdao.service.model.GrgModelService;
import com.grgbanking.wangdao.service.model.MilvusService;
import com.grgbanking.wangdao.service.write.ISentenceClassificationRelService;
import com.grgbanking.wangdao.service.write.IUserFavorRelService;
import com.grgbanking.wangdao.service.write.IWriteClassificationService;
import com.grgbanking.wangdao.service.write.IWriteSentenceService;
import com.wuwenze.poi.ExcelKit;
import io.milvus.v2.common.DataType;
import io.milvus.v2.common.IndexParam;
import io.milvus.v2.service.collection.request.CreateCollectionReq;
import io.milvus.v2.service.vector.response.SearchResp;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author huangliwen
 * @date 2025/6/3 14:51
 * @description:
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WriteSentenceServiceImpl extends ServiceImpl<WriteSentenceMapper, WriteSentence> implements IWriteSentenceService {


    private final IWriteClassificationService classificationService;

    private final ISentenceClassificationRelService relService;

    private final IUserFavorRelService userFavorRelService;

    private final MilvusService milvusService;

    private final GrgModelService grgModelService;

    private final ModelConfig modelConfig;

    private final SysConfigMapper sysConfigMapper;

    @Lazy
    @Autowired
    private IWriteSentenceService selfProxy;

    public static final String SENTENCE_COLLECTION_NAME = "write_sentence_collection";


    @org.springframework.beans.factory.annotation.Value("${milvus.enabled:true}")
    private boolean milvusEnabled;

    @PostConstruct
    public void initCollection() {
        if (!milvusEnabled) {
            log.info("[Milvus] disabled, skip sentence collection init");
            return;
        }
        // 1.检查 collection是否存在，不存在则创建
        try {
            boolean hasCollection = milvusService.hasCollection(SENTENCE_COLLECTION_NAME);
            if(hasCollection){
                return;
            }
            int vectorSize = this.getVectorSize();
            List<CreateCollectionReq.FieldSchema> schemaList = CollectionUtil.newArrayList();
            // 通用字段
            schemaList.add(CreateCollectionReq.FieldSchema.builder().name("id").dataType(DataType.Int64).isPrimaryKey(true).build());
            schemaList.add(CreateCollectionReq.FieldSchema.builder().name("vectorValue").dataType(DataType.FloatVector).dimension(vectorSize).maxLength(vectorSize).build());
            // 通用索引
            List<IndexParam> indexParams = CollectionUtil.newArrayList();
            indexParams.add(IndexParam.builder().fieldName("vectorValue").indexName("idx_vector").indexType(IndexParam.IndexType.FLAT).metricType(IndexParam.MetricType.COSINE).build());
            CreateCollectionReq req = CreateCollectionReq.builder()
                    .collectionName(SENTENCE_COLLECTION_NAME)
                    .collectionSchema(CreateCollectionReq.CollectionSchema.builder().fieldSchemaList(schemaList).build())
                    .indexParams(indexParams)
                    .build();
            milvusService.createCollection(req);
        } catch (Exception e) {
            // Milvus不可用时不阻断应用启动，仅告警
            log.error("[Milvus] 初始化金句向量集合失败，集合：{}，应用继续运行，向量检索功能不可用", SENTENCE_COLLECTION_NAME, e);
        }
    }



    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addSentence(WriteSentenceAddRequest req) {
        // 合规检查
        List<WriteClassification> classificationsList = classificationService.getClassificationByIdsAndType(req.getSubClassificationIds(), WriteBizConstants.TYPE_SENTENCE);
        Assert.isTrue(CollectionUtil.isNotEmpty(classificationsList), "分类不存在");
        WriteSentence isExists = getSentenceByContent(req.getSentenceContent());
        Assert.isTrue(ObjectUtil.isEmpty(isExists), "金句内容已存在");
        // 保存金句
        WriteSentence sentence = new WriteSentence();
        sentence.setLeaderName(req.getLeaderName());
        sentence.setSentenceScene(req.getSentenceScene());
        sentence.setSentenceContent(req.getSentenceContent());
        sentence.setSentenceScene(req.getSentenceScene());
        this.save(sentence);

        saveSentenceClassificationRel(sentence, classificationsList);

        //提取向量特征用于检索
        List<Float> embedding = this.embedding(sentence.getSentenceContent());
        JSONObject json = new JSONObject();
        json.put("id",sentence.getId());
        json.put("vectorValue",embedding);
        milvusService.insert(SENTENCE_COLLECTION_NAME,CollectionUtil.newArrayList(json));
        return sentence.getId();
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long updateSentence(Long id, WriteSentenceAddRequest req) {
        WriteSentence sentence = this.getById(id);
        Assert.isTrue(ObjectUtil.isNotNull(sentence), "金句不存在");
        if(!req.getSentenceContent().equals(sentence.getSentenceContent())){
            WriteSentence isExists = getSentenceByContent(req.getSentenceContent());
            Assert.isTrue(ObjectUtil.isEmpty(isExists), "金句内容已存在");
        }
        // 更新金句
        sentence.setLeaderName(req.getLeaderName());
        sentence.setSentenceScene(req.getSentenceScene());
        sentence.setSentenceContent(req.getSentenceContent());
        this.updateById(sentence);
        // 合规检查
        List<WriteClassification> classificationsList = classificationService.getClassificationByIdsAndType(req.getSubClassificationIds(), WriteBizConstants.TYPE_SENTENCE);
        Assert.isTrue(CollectionUtil.isNotEmpty(classificationsList), "分类不存在");
        relService.deleteBySentenceId(id);
        saveSentenceClassificationRel(sentence, classificationsList);

        if(!req.getSentenceContent().equals(sentence.getSentenceContent())){
            List<Float> embedding = this.embedding(req.getSentenceContent());
            JSONObject json = new JSONObject();
            json.put("id",sentence.getId());
            json.put("vectorValue",embedding);
            milvusService.upsert(SENTENCE_COLLECTION_NAME,CollectionUtil.newArrayList(json));
        }
        return id;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long deleteSentence(Long id) {
        WriteSentence sentence = this.getById(id);
        Assert.isTrue(ObjectUtil.isNotNull(sentence), "金句不存在");
        relService.deleteBySentenceId(id);
        this.removeById(id);
        milvusService.delete(SENTENCE_COLLECTION_NAME,CollectionUtil.newArrayList(sentence.getId()));
        return id;
    }

    @Override
    public IPage<WriteSentenceResponse> queryPage(WriteSentenceQueryRequest req) {
        Page<WriteSentenceResponse> page = new Page<>(req.getPageNo(), req.getPageSize());
        IPage<WriteSentenceResponse> res = baseMapper.queryPage(page, req);
        return res;
    }

    @Override
    public WriteSentence getSentenceByContent(String content) {
        LambdaQueryWrapper<WriteSentence> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WriteSentence::getSentenceContent, content)
                .last("LIMIT 1");
        return this.getOne(queryWrapper);
    }

    @Override
    public WriteSentenceImportResponse batchImport(MultipartFile file) throws IOException, InvalidFormatException {
        WriteSentenceImportResponse result = new WriteSentenceImportResponse();
        List<WriteSentenceImportFail> failList = CollectionUtil.newArrayList();
        result.setFailList(failList);

        // 1. 校验文件类型
        String filename = file.getOriginalFilename();
        if (filename == null || !filename.matches("^.+\\.(?i)(xls|xlsx)$")) {
            throw new BaseException("请上传Excel文件");
        }


        // 2. 读取 Excel 数据
        List<WriteSentenceExcelDTO> successList = CollectionUtil.newArrayList();
        EasyExcel.read(file.getInputStream(), WriteSentenceExcelDTO.class,new ReadListener<WriteSentenceExcelDTO>() {

            private static final int BATCH_SIZE = 2000;

            private int totalCount = 0;

            private List<WriteSentenceExcelDTO> successList = CollectionUtil.newArrayList();

            @Override
            public void invoke(WriteSentenceExcelDTO valueData, AnalysisContext analysisContext) {
                successList.add(valueData);
                totalCount++;
                if(successList.size() >= BATCH_SIZE){
                    selfProxy.processBatch(successList, result);
                    // processBatch(successList, result, contentSet);
                    successList.clear();
                }
            }

            @Override
            public void doAfterAllAnalysed(AnalysisContext analysisContext) {
                selfProxy.processBatch(successList, result);
                log.info("Excel读取完成,文件名:{},行数：{}",filename,totalCount);
            }

            @Override
            public void invokeHead(Map<Integer, ReadCellData<?>> headMap, AnalysisContext context) {
                //校验表头一致性
                Map<Integer, String> head = ConverterUtils.convertToStringMap(headMap, context);
                List<String> expectedHeaders = Arrays.asList("标签", "金句内容", "领导人", "金句场景");
                for(int i = 0;i<expectedHeaders.size();i++){
                    if (!expectedHeaders.get(i).equals(head.get(i))){
                        throw new BaseException("Excel表头不匹配，请使用标准模板上传。期望表头为：" + expectedHeaders);
                    }
                }
            }
        }).charset(Charset.forName("UTF-8")).sheet().doRead();
        result.setTotal(result.getSuccess() + result.getFail());
        return result;
    }

    @Override
    public void templateDownload(HttpServletResponse response) {
        WriteSentenceExcelDTO dto = new WriteSentenceExcelDTO();
        dto.setTags("示例:标签1-子标签1,标签2-子标签2");
        dto.setSentenceContent("示例: 像风一样自由。");
        List<WriteSentenceExcelDTO> list = CollectionUtil.newArrayList(dto);
        ExcelKit.$Export(WriteSentenceExcelDTO.class, response).downXlsx(list,true);
    }

    @Override
    public Long favorSentence(Long id) {
        UserFavorRel rel = userFavorRelService.getRelByBizId(id,WriteBizConstants.TYPE_SENTENCE);
        Assert.isTrue(ObjectUtil.isNull(rel), "当前用户已收藏该金句");
        userFavorRelService.addRel(id,WriteBizConstants.TYPE_SENTENCE,AuthenticationContextHolder.getUserId());
        return id;
    }

    @Override
    public Long unFavorSentence(Long id) {
        UserFavorRel rel = userFavorRelService.getRelByBizId(id,WriteBizConstants.TYPE_SENTENCE);
        Assert.isTrue(ObjectUtil.isNotNull(rel), "当前用户未收藏该金句");
        userFavorRelService.removeById(rel.getId());
        return id;
    }

    @Override
    public IPage<WriteSentenceResponse> queryMyFavorPage(WriteSentenceQueryRequest req) {
        Page<WriteSentenceResponse> page = new Page<>(req.getPageNo(), req.getPageSize());
        req.setIsOnlyFavor(true);
        IPage<WriteSentenceResponse> res = baseMapper.queryPage(page, req);
        return res;
    }

    @Override
    public List<WriteSentence> getSuggesstionSentence(WriteSentenceSearchRequest req) {
        List<Float> embedding = this.embedding(req.getText());
        List<List<SearchResp.SearchResult>> searchList = milvusService.search(SENTENCE_COLLECTION_NAME, embedding, 300);
        List<SearchResp.SearchResult> topKList = searchList.get(0);
        List<Long> sentenceIdList =  CollectionUtil.newArrayList();
        if(CollectionUtil.isNotEmpty(topKList)){
            for (SearchResp.SearchResult searchResult : topKList) {
                sentenceIdList.add(Convert.toLong(searchResult.getId()));
            }
        }

        // 过滤标签
        if(CollectionUtil.isNotEmpty(req.getSubClassificationIds())){
            List<SentenceClassificationRel> rel = relService.getRelByClassficationIds(req.getSubClassificationIds());
            HashSet<Long> relSet = CollectionUtil.newHashSet(rel.stream().map(SentenceClassificationRel::getSentenceId).collect(Collectors.toList()));
            sentenceIdList = sentenceIdList.stream().filter(relSet::contains).collect(Collectors.toList());
        }
        if(CollectionUtil.isNotEmpty(req.getExcludeSentenceIds())){
            HashSet<Long> excludeSet = CollectionUtil.newHashSet(req.getExcludeSentenceIds());
            sentenceIdList = sentenceIdList.stream().filter(id ->!excludeSet.contains(id)).collect(Collectors.toList());
        }

        if(CollectionUtil.isNotEmpty(sentenceIdList)){
            List<WriteSentence> filterSentenceEntityList = this.listByIds(sentenceIdList);
            // 重排序
            if(CollectionUtil.isNotEmpty(filterSentenceEntityList)){
                List<WriteSentence> sentence = this.rerank( req.getText(), filterSentenceEntityList);
                return sentence;
            }
        }
        return null;
    }

    @Override
    public void batchDeleteSentence(WriteDeleteRequest req) {
        if(CollectionUtil.isEmpty(req.getIds())){
            return;
        }
        LambdaQueryWrapper<WriteSentence> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(WriteSentence::getId,req.getIds());
        this.remove(queryWrapper);
        relService.deleteBySentenceIds(req.getIds());
        milvusService.delete(SENTENCE_COLLECTION_NAME, Convert.toList(Object.class,req.getIds()));

    }


    private void saveSentenceClassificationRel(WriteSentence sentence, List<WriteClassification> classificationsList) {
        // 保存关系
        List<SentenceClassificationRel> relList = CollectionUtil.newArrayList();
        for (WriteClassification classification : classificationsList) {
            SentenceClassificationRel rel = new SentenceClassificationRel();
            rel.setSubClassificationId(classification.getId());
            rel.setSentenceId(sentence.getId());
            relList.add(rel);

        }
        relService.saveBatch(relList);
    }

    private int getVectorSize() {
        List<Float> embedding = this.embedding("getVectorSize");
        return embedding.size();
    }

    @Transactional(rollbackFor = Exception.class)
    public void processBatch(List<WriteSentenceExcelDTO> successList, WriteSentenceImportResponse result){
        // 3. 保存数据
        List<WriteSentenceAddRequest> sentenceListToSave = CollectionUtil.newArrayList();
        HashMap<String,List<Long>> tagMap = MapUtil.newHashMap();
        List<WriteSentenceImportFail> failList = result.getFailList();
        for (WriteSentenceExcelDTO dto : successList) {
            try {
                // 校验金句内容
                WriteSentence isExists = getSentenceByContent(dto.getSentenceContent());
                if(ObjectUtil.isNotNull(isExists)){
                    throw new BaseException("金句已存在");
                }
                if (StrUtil.isEmpty(dto.getSentenceContent())) {
                    throw new BaseException("金句内容不能为空");
                }

                // 保存金句
                WriteSentenceAddRequest sentence = new WriteSentenceAddRequest();
                sentence.setSentenceContent(dto.getSentenceContent());
                sentence.setLeaderName(dto.getLeaderName());
                sentence.setSentenceScene(dto.getSentenceScene());
                sentence.setSubClassificationIds(CollectionUtil.newArrayList());
                // 解析标签，插入 sentence_classification_rel
                if (StrUtil.isNotEmpty(dto.getTags())) {
                    String[] tagArray = dto.getTags().split(",");
                    for (String tag : tagArray) {
                        String[] levels = tag.split("-");
                        if (levels.length != 2) {
                            throw new BaseException("标签格式不正确：" + tag);
                        }
                        WriteClassificationAddRequest writeClassificationAddRequest = new WriteClassificationAddRequest();
                        writeClassificationAddRequest.setClassificationName(levels[0].trim());
                        writeClassificationAddRequest.setSubClassificationName(levels[1].trim());
                        writeClassificationAddRequest.setClassificationType(WriteBizConstants.TYPE_SENTENCE);
                        Long id = classificationService.addClassificationIfNotExist(writeClassificationAddRequest);
                        sentence.getSubClassificationIds().add(id);
                    }
                }
                result.setSuccess(result.getSuccess() + 1);
                sentenceListToSave.add(sentence);
                tagMap.put(sentence.getSentenceContent(),sentence.getSubClassificationIds());
            } catch (Exception e) {
                result.setFail(result.getFail() + 1);
                WriteSentenceImportFail fail = new WriteSentenceImportFail();
                fail.setRowData(dto);
                fail.setReason(e.getMessage());
                failList.add(fail);
            }
        }
        // 4. 批量保存金句
        List<WriteSentence> sentenceList = CollectionUtil.newArrayList();
        List<SentenceClassificationRel> relList = CollectionUtil.newArrayList();
        for (WriteSentenceAddRequest sentence : sentenceListToSave){
            WriteSentence sentenceEntity = new WriteSentence();
            sentenceEntity.setSentenceContent(sentence.getSentenceContent());
            sentenceEntity.setLeaderName(sentence.getLeaderName());
            sentenceEntity.setSentenceScene(sentence.getSentenceScene());
            sentenceList.add(sentenceEntity);
        }
        saveBatch(sentenceList);
        if(CollectionUtil.isNotEmpty(sentenceList)){
            //提取向量特征用于检索
            List<GrgEmbeddingData> grgEmbeddingData = this.embeddingList(sentenceList.stream().map(WriteSentence::getSentenceContent).collect(Collectors.toList()));

            List<JSONObject> embeddingList = CollectionUtil.newArrayList();
            for (int i = 0; i < sentenceList.size(); i ++) {
                JSONObject json = new JSONObject();
                json.put("id", sentenceList.get(i).getId());
                json.put("vectorValue",grgEmbeddingData.get(i).getEmbedding());
                embeddingList.add(json);
            }
            milvusService.insert(SENTENCE_COLLECTION_NAME,embeddingList);
        }
        for (WriteSentence s : sentenceList){
            List<Long> subClassificationIds = tagMap.get(s.getSentenceContent());
            for (Long subClassificationId : subClassificationIds){
                SentenceClassificationRel rel = new SentenceClassificationRel();
                rel.setSentenceId(s.getId());
                rel.setSubClassificationId(subClassificationId);
                relList.add(rel);
            }
        }
        relService.saveBatch(relList);
    }

    @Override
    public String mergeSentence(WriteSentenceSearchRequest req) {
        String apiUrl = sysConfigMapper.getValueByCode(SysConfigEnum.AI_WRITE_SENTENCE_MERGE.getCode());
        HashMap<String, Object> paramMap = MapUtil.newHashMap();
        paramMap.put("content",req.getText());
        paramMap.put("quotation",req.getSentenceContent());
        try {
            String body = HttpRequest.post(apiUrl).body(JSONUtil.toJsonStr(paramMap)).execute().body();
            cn.hutool.json.JSONObject jsonObject = JSONUtil.parseObj(body);
            String result = jsonObject.getStr("data");
            return result;

        }catch (Exception e){
            log.error("调用灵感融合接口失败：{}",e.getMessage());
            throw new BaseException("调用算法服务失败");
        }
    }


    private List<WriteSentence> rerank(String content, List<WriteSentence> sentenceList){
        List<WriteSentence> res = CollectionUtil.newArrayList();
        List<String> sentenceContentList = sentenceList.stream().map(WriteSentence::getSentenceContent).collect(Collectors.toList());
        GrgRerankResult rerankResult = grgModelService.rerank(modelConfig.getRerankModel(), content, sentenceContentList);
        Assert.isTrue(ObjectUtil.isNotNull(rerankResult),"重排序失败");
        Assert.isTrue(CollectionUtil.isNotEmpty(rerankResult.getResults()),"重排序失败");
        if(rerankResult.getResults().size() > 5){
            for (int i = 0; i < 5; i++){
                res.add(sentenceList.get(rerankResult.getResults().get(i).getIndex()));
            }
            return res;

        }else {
            return  sentenceList;
        }
    }

    private List<Float> embedding(String content) {
        GrgEmbeddingResult embeddingResult = grgModelService.embedding(modelConfig.getEmbeddingModel(), CollectionUtil.newArrayList(content));
        Assert.isTrue(ObjectUtil.isNotNull(embeddingResult),"提取特征向量失败");
        Assert.isTrue(CollectionUtil.isNotEmpty(embeddingResult.getData()),"提取特征向量失败");
        return embeddingResult.getData().get(0).getEmbedding();
    }

    private List<GrgEmbeddingData> embeddingList(List<String> content) {
        GrgEmbeddingResult embeddingResult = grgModelService.embedding(modelConfig.getEmbeddingModel(), content);
        Assert.isTrue(ObjectUtil.isNotNull(embeddingResult),"提取特征向量失败");
        Assert.isTrue(CollectionUtil.isNotEmpty(embeddingResult.getData()),"提取特征向量失败");
        return embeddingResult.getData();
    }
}
