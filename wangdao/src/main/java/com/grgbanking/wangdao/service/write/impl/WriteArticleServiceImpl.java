package com.grgbanking.wangdao.service.write.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.file.FileNameUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.grgbanking.wangdao.base.config.ModelConfig;
import com.grgbanking.wangdao.base.constant.WriteBizConstants;
import com.grgbanking.wangdao.base.security.AuthenticationContextHolder;
import com.grgbanking.wangdao.domain.model.*;
import com.grgbanking.wangdao.domain.param.model.GrgEmbeddingResult;
import com.grgbanking.wangdao.domain.param.model.GrgRerankResult;
import com.grgbanking.wangdao.domain.param.write.calssification.WriteClassificationAddRequest;
import com.grgbanking.wangdao.domain.param.write.common.WriteDeleteRequest;
import com.grgbanking.wangdao.domain.param.write.example.WriteExampleArticleAddRequest;
import com.grgbanking.wangdao.domain.param.write.example.WriteExampleArticleQueryRequest;
import com.grgbanking.wangdao.domain.param.write.example.WriteExampleArticleResponse;
import com.grgbanking.wangdao.mapper.WriteArticleMapper;
import com.grgbanking.wangdao.service.model.GrgModelService;
import com.grgbanking.wangdao.service.model.MilvusService;
import com.grgbanking.wangdao.service.write.IUserFavorRelService;
import com.grgbanking.wangdao.service.write.IWriteArticleService;
import com.grgbanking.wangdao.service.write.IWriteClassificationService;
import io.milvus.v2.common.DataType;
import io.milvus.v2.common.IndexParam;
import io.milvus.v2.service.collection.request.CreateCollectionReq;
import io.milvus.v2.service.vector.response.SearchResp;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.archivers.zip.ZipArchiveInputStream;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;

/**
 * @author huangliwen
 * @date 2025/6/5 11:12
 * @description:
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WriteArticleServiceImpl extends ServiceImpl<WriteArticleMapper, WriteArticle> implements IWriteArticleService {

    private final IWriteClassificationService classificationService;

    private final IUserFavorRelService userFavorRelService;

    private final MilvusService milvusService;

    private final GrgModelService grgModelService;

    private final ModelConfig modelConfig;

    private final ThreadPoolTaskExecutor articleImportTaskExecutor;

    private final int BATCH_SIZE = 2000;

    public static final String ARTICLE_COLLECTION_NAME = "write_article_collection";


    @org.springframework.beans.factory.annotation.Value("${milvus.enabled:true}")
    private boolean milvusEnabled;

    @PostConstruct
    public void initCollection() {
        if (!milvusEnabled) {
            log.info("[Milvus] disabled, skip article collection init");
            return;
        }
        // 1.检查 collection是否存在，不存在则创建
        try {
            boolean hasCollection = milvusService.hasCollection(ARTICLE_COLLECTION_NAME);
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
                    .collectionName(ARTICLE_COLLECTION_NAME)
                    .collectionSchema(CreateCollectionReq.CollectionSchema.builder().fieldSchemaList(schemaList).build())
                    .indexParams(indexParams)
                    .build();
            milvusService.createCollection(req);
        } catch (Exception e) {
            // Milvus不可用时不阻断应用启动，仅告警
            log.error("[Milvus] 初始化范文向量集合失败，集合：{}，应用继续运行，向量检索功能不可用", ARTICLE_COLLECTION_NAME, e);
        }
    }

    @Override
    public Long addArticle(WriteExampleArticleAddRequest req) {
        checkParam(req);
        WriteArticle article = new WriteArticle();
        article.setSubClassificationId(req.getSubClassificationId());
        article.setArticleTitle(req.getWriteTitle());
        article.setArticleContent(req.getWriteContent());
        this.save(article);

        //提取向量特征用于检索
        List<Float> embedding = this.embedding(article.getArticleContent());
        com.alibaba.fastjson.JSONObject json = new com.alibaba.fastjson.JSONObject();
        json.put("id",article.getId());
        json.put("vectorValue",embedding);
        milvusService.insert(ARTICLE_COLLECTION_NAME,CollectionUtil.newArrayList(json));
        return article.getId();
    }


    @Override
    public IPage<WriteExampleArticleResponse> queryPage(WriteExampleArticleQueryRequest req) {
        IPage<WriteExampleArticleResponse> page = new Page<>(req.getPageNo(), req.getPageSize());
        IPage<WriteExampleArticleResponse> res = baseMapper.queryPage(page,req);
        return res;
    }

    @Override
    public Long deleteArticle(Long id) {
        this.removeById(id);
        milvusService.delete(ARTICLE_COLLECTION_NAME,CollectionUtil.newArrayList(id));
        return id;
    }

    @Override
    public Long updateArticle(Long id, WriteExampleArticleAddRequest req) {
        checkParam(req);
        WriteArticle article = getById(id);
        Assert.isTrue(ObjectUtil.isNotNull(article), "范文不存在");
        article.setSubClassificationId(req.getSubClassificationId());
        article.setArticleTitle(req.getWriteTitle());
        article.setArticleContent(req.getWriteContent());
        this.updateById(article);

        if(!req.getWriteContent().equals(article.getArticleContent())){
            List<Float> embedding = this.embedding(req.getWriteContent());
            com.alibaba.fastjson.JSONObject json = new com.alibaba.fastjson.JSONObject();
            json.put("id",article.getId());
            json.put("vectorValue",embedding);
            milvusService.upsert(ARTICLE_COLLECTION_NAME,CollectionUtil.newArrayList(json));
        }

        return id;
    }



    @Override
    public WriteExampleArticleResponse getArticleDetail(Long id) {
        WriteExampleArticleResponse res = baseMapper.getArticleDetail(id);
        return res;
    }

    @Override
    public IPage<WriteExampleArticleResponse> queryMyFavorPage(WriteExampleArticleQueryRequest req) {
        req.setOnlyFavor(true);
        req.setUserId(AuthenticationContextHolder.getUserId());
        IPage<WriteExampleArticleResponse> res = queryPage(req);
        return res;
    }

    @Override
    public Long favorArticle(Long id) {
        UserFavorRel rel = userFavorRelService.getRelByBizId(id, WriteBizConstants.TYPE_ARTICLE);
        Assert.isTrue(ObjectUtil.isNull(rel), "当前用户已收藏该范文");
        userFavorRelService.addRel(id, WriteBizConstants.TYPE_ARTICLE, AuthenticationContextHolder.getUserId());
        return id;
    }

    @Override
    public Long unFavorArticle(Long id) {
        UserFavorRel rel = userFavorRelService.getRelByBizId(id, WriteBizConstants.TYPE_ARTICLE);
        Assert.isTrue(ObjectUtil.isNotNull(rel), "当前用户未收藏该范文");
        userFavorRelService.removeById(rel.getId());
        return id;
    }

    @Override
    public boolean existByClassificationId(Long subClassificationId) {
        LambdaQueryWrapper<WriteArticle> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WriteArticle::getSubClassificationId, subClassificationId)
                .last("LIMIT 1");
        return this.count(queryWrapper) > 0;
    }

    @Override
    public List<WriteExampleArticleResponse> getSuggesstionArticle(String keyword) {
        //Assert.isTrue(StrUtil.isNotEmpty(keyword), "搜索关键字不能为空");
        if(StrUtil.isEmpty(keyword)){
            keyword = "";
        }
        List<Float> embedding = this.embedding(keyword);
        List<List<SearchResp.SearchResult>> searchList = milvusService.search(ARTICLE_COLLECTION_NAME, embedding, 100);
        List<SearchResp.SearchResult> topKList = searchList.get(0);
        List<Long> articleIdList =  CollectionUtil.newArrayList();
        if(CollectionUtil.isNotEmpty(topKList)){
            for (SearchResp.SearchResult searchResult : topKList) {
                articleIdList.add(Convert.toLong(searchResult.getId()));
            }
        }else {
            return Collections.emptyList();
        }
        List<WriteArticle> writeArticleList = this.listByIds(articleIdList);
        if(CollectionUtil.isNotEmpty(writeArticleList)){
            List<WriteArticle> rerankList = this.rerank(keyword, writeArticleList);
            List<WriteExampleArticleResponse> res = rerankList.stream()
                    .map(x->{
                        WriteExampleArticleResponse tmp = new WriteExampleArticleResponse();
                        tmp.setId(x.getId());
                        tmp.setWriteContent(x.getArticleContent());
                        tmp.setSubClassificationId(x.getSubClassificationId());
                        tmp.setWriteTitle(x.getArticleTitle());
                        return tmp;
                    })
                    .collect(Collectors.toList());

            return res;
        }
        return Collections.emptyList();
    }


    public String uploadSampleZip(MultipartFile file) throws IOException {
        StringBuilder res = new StringBuilder();
        // 临时目录
        File tempDir = Files.createTempDirectory("sampleLib").toFile();
        // 解压zip
        unzip(file.getInputStream(), tempDir);
        // 处理解压后目录
        batchImport(tempDir, file.getOriginalFilename());
        // 清理临时目录（可异步删除）
        FileUtils.deleteDirectory(tempDir);
        return res.toString();
    }

    @Override
    public List<WriteArticle> selectByIds(List<Long> ids) {
        return baseMapper.selectBatchIds(ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDelete(WriteDeleteRequest req) {
        if(CollectionUtil.isEmpty(req.getIds())){
            return;
        }
        LambdaQueryWrapper<WriteArticle> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(WriteArticle::getId, req.getIds());
        this.remove(queryWrapper);
        milvusService.delete(ARTICLE_COLLECTION_NAME,Convert.toList(Object.class, req.getIds()));
    }

    private void checkParam(WriteExampleArticleAddRequest req) {
        Long subClassificationId = req.getSubClassificationId();
        List<WriteClassification> classificationList = classificationService.getClassificationByIdsAndType(CollectionUtil.newArrayList(subClassificationId), WriteBizConstants.TYPE_ARTICLE);
        Assert.isTrue(CollectionUtil.isNotEmpty(classificationList), "二级分类不存在或不是范文分类");

    }

    private int getVectorSize() {
        List<Float> embedding = this.embedding("getVectorSize");
        return embedding.size();
    }

    private List<Float> embedding(String content) {
        GrgEmbeddingResult embeddingResult = grgModelService.embedding(modelConfig.getEmbeddingModel(), CollectionUtil.newArrayList(content));
        Assert.isTrue(ObjectUtil.isNotNull(embeddingResult),"提取特征向量失败");
        Assert.isTrue(CollectionUtil.isNotEmpty(embeddingResult.getData()),"提取特征向量失败");
        return embeddingResult.getData().get(0).getEmbedding();
    }

    private List<List<Float>> embeddingList(List<String> contentList) {
        GrgEmbeddingResult embeddingResult = grgModelService.embedding(modelConfig.getEmbeddingModel(), contentList);
        Assert.isTrue(ObjectUtil.isNotNull(embeddingResult),"提取特征向量失败");
        Assert.isTrue(CollectionUtil.isNotEmpty(embeddingResult.getData()),"提取特征向量失败");
        return embeddingResult.getData().stream().map(x->x.getEmbedding()).collect(Collectors.toList());
    }


    private List<WriteArticle> rerank(String content, List<WriteArticle> articleList){
        List<String> articleContentList = articleList.stream().map(WriteArticle::getArticleContent).collect(Collectors.toList());
        GrgRerankResult rerankResult = grgModelService.rerank(modelConfig.getRerankModel(), content, articleContentList);
        Assert.isTrue(ObjectUtil.isNotNull(rerankResult),"重排序失败");
        Assert.isTrue(CollectionUtil.isNotEmpty(rerankResult.getResults()),"重排序失败");
        List<WriteArticle> res = CollectionUtil.newArrayList();
        for (int i = 0; i < rerankResult.getResults().size(); i++) {
            // 取前5条参考文档
            if(i >= 5){
                break;
            }
            int index = rerankResult.getResults().get(i).getIndex();
            res.add(articleList.get(index));
        }
        return res;
    }

    private void unzip(InputStream zipInput, File destDir) throws IOException {

        try (ZipArchiveInputStream zis = new ZipArchiveInputStream(zipInput)) {
            ZipEntry entry;
            while ((entry = (ZipEntry) zis.getNextEntry()) != null) {
                File newFile = new File(destDir, entry.getName());
                if (entry.isDirectory()) {
                    newFile.mkdirs();
                } else {
                    newFile.getParentFile().mkdirs();
                    try (FileOutputStream fos = new FileOutputStream(newFile)) {
                        IOUtils.copy(zis, fos);
                    }
                }
            }
        }
    }


    private void batchImport(File rootDir, String fileName){
        if (!rootDir.exists() || !rootDir.isDirectory()) {
            throw new IllegalArgumentException("目录不存在");
        }
        rootDir = tryDownOneLevel(rootDir, fileName);
        List<WriteArticle> buffer = new ArrayList<>(BATCH_SIZE);

        // 遍历一级文件夹
        for (File categoryDir : rootDir.listFiles(File::isDirectory)) {
            String categoryName = categoryDir.getName();
            for (File jsonFile : categoryDir.listFiles((dir, name) -> name.endsWith(".json"))) {
                String subCategoryName = FileNameUtil.mainName(jsonFile.getName());
                WriteClassificationAddRequest writeClassificationAddRequest = new WriteClassificationAddRequest();
                writeClassificationAddRequest.setClassificationType(WriteBizConstants.TYPE_ARTICLE);
                writeClassificationAddRequest.setClassificationName(categoryName);
                writeClassificationAddRequest.setSubClassificationName(subCategoryName);
                Long subCategoryId = classificationService.addClassificationIfNotExist(writeClassificationAddRequest); // 二级分类
                // 解析jsonArray
                String jsonStr = FileUtil.readString(jsonFile, StandardCharsets.UTF_8);
                try {
                    JSONArray arr = JSONUtil.parseArray(jsonStr);
                    for (Object obj : arr) {
                        JSONObject essayObj = (JSONObject) obj;
                        String title = essayObj.getStr("标题");
                        String content = essayObj.getStr("主要内容");
                        WriteExampleArticleAddRequest req = new WriteExampleArticleAddRequest();
                        req.setWriteTitle(title);
                        req.setWriteContent(content);
                        req.setSubClassificationId(subCategoryId);
                        checkParam(req);
                        WriteArticle article = new WriteArticle();
                        article.setSubClassificationId(req.getSubClassificationId());
                        article.setArticleTitle(req.getWriteTitle());
                        article.setArticleContent(req.getWriteContent());
                        buffer.add(article);
                        if (buffer.size() >= BATCH_SIZE) {
                            saveBatchAndMilvus(buffer);
                            buffer.clear();
                        }
                    }
                }catch (Exception e) {
                    log.error("范文解析失败:{} " ,jsonFile.getName() + e.getMessage() );
                }
            }
        }
        // 剩余数据最后一次批量导入
        if (!buffer.isEmpty()) {
            saveBatchAndMilvus(buffer);
        }
    }

    /** 先批量写MySQL，再批量embedding，再批量写Milvus */
    private void saveBatchAndMilvus(List<WriteArticle> articleList) {
        // 1. 批量写MySQL
        this.saveBatch(articleList, BATCH_SIZE);
        // 2. 批量提取embedding
        List<String> contents = articleList.stream()
                .map(WriteArticle::getArticleContent)
                .collect(Collectors.toList());
        List<List<Float>> embeddingList = embeddingList(contents);

        // 3. 批量封装Milvus对象
        List<com.alibaba.fastjson.JSONObject> milvusBatch = CollectionUtil.newArrayList();
        for (int i = 0; i < articleList.size(); i++) {
            WriteArticle article = articleList.get(i);
            List<Float> embedding = embeddingList.get(i);
            com.alibaba.fastjson.JSONObject milvusObj = new com.alibaba.fastjson.JSONObject();
            milvusObj.put("id", article.getId()); // 确认ID已经自动回填
            milvusObj.put("vectorValue", embedding);
            milvusBatch.add(milvusObj);
        }
        // 4. 批量插入Milvus
        milvusService.insert(ARTICLE_COLLECTION_NAME, milvusBatch);
    }


    private File tryDownOneLevel(File rootDir, String fileName) {
        String pureFileName = fileName;
        if (pureFileName.endsWith(".zip")) {
            pureFileName = pureFileName.substring(0, pureFileName.length() - 4);
        }
        File[] dirs = rootDir.listFiles(File::isDirectory);
        if (dirs != null) {
            for (File dir : dirs) {
                if (dir.getName().equals(pureFileName)) {
                    return dir;
                }
            }
        }
        return rootDir;
    }
}
