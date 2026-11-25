package com.grgbanking.wangdao.service.write.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.grgbanking.wangdao.base.constant.SysConfigEnum;
import com.grgbanking.wangdao.domain.model.WriteArticle;
import com.grgbanking.wangdao.domain.model.WriteDoc;
import com.grgbanking.wangdao.domain.model.WriteDocCompare;
import com.grgbanking.wangdao.domain.model.WriteMaterial;
import com.grgbanking.wangdao.domain.param.enums.DocTypeEnum;
import com.grgbanking.wangdao.domain.param.write.parser.FileParserResultDTO;
import com.grgbanking.wangdao.domain.param.write.compare.WriteCompareDocRequest;
import com.grgbanking.wangdao.domain.param.write.compare.WriteCompareDocResponse;
import com.grgbanking.wangdao.mapper.SysConfigMapper;
import com.grgbanking.wangdao.service.system.ISysFileParserService;
import com.grgbanking.wangdao.service.write.IWriteArticleService;
import com.grgbanking.wangdao.service.write.IWriteCompareService;
import com.grgbanking.wangdao.service.write.IWriteDocCompareService;
import com.grgbanking.wangdao.service.write.IWriteDocService;
import com.grgbanking.wangdao.service.write.IWriteMaterialService;
import com.grgbanking.wangdao.utils.HttpUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;


/**
 * @author zting5
 * @description
 * @date 2025/7/1 14:18
 * @since
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WriteCompareServiceImpl implements IWriteCompareService {

    private final SysConfigMapper sysConfigMapper;

    private final IWriteDocService writeDocService;

    private final IWriteMaterialService writeMaterialService;

    private final IWriteArticleService writeArticleService;

    private final ISysFileParserService fileParserService;

    private final IWriteDocCompareService writeDocCompareService;

    @Override
    public WriteCompareDocResponse docCompare(WriteCompareDocRequest docRequest) {
        WriteCompareDocResponse response = new WriteCompareDocResponse();
        String apiUrl = sysConfigMapper.getValueByCode(SysConfigEnum.AI_WRITE_COMPARE_URL.getCode());
        Map<String, Object> sourceDoc = parseContentById(docRequest.getSourceDoc().getId(), docRequest.getSourceDoc().getType());
        Map<String, Object> targetDoc = parseContentById(docRequest.getTargetDoc().getId(), docRequest.getTargetDoc().getType());
        response.setSourceContent(sourceDoc.get("content").toString())
                .setSourceFileName(sourceDoc.get("title").toString())
                .setTargetContent(targetDoc.get("content").toString())
                .setTargetFileName(targetDoc.get("title").toString());
        JSONObject request = new JSONObject();
        String text1 = response.getSourceContent(), text2 = response.getTargetContent();
        if (docRequest.getSourceDoc().getType().equals(DocTypeEnum.WRITE_MY_DOC.getCode())) {
            text1 = jsoupParseWithLineBreak(response.getSourceContent());
        }
        if (docRequest.getTargetDoc().getType().equals(DocTypeEnum.WRITE_MY_DOC.getCode())) {
            text2 = jsoupParseWithLineBreak(response.getTargetContent());
        }
        request.put("text1", text1);
        request.put("text2", text2);
        request.put("time_out", 1);

        String requestBody = request.toJSONString();
        JSONObject responseObj = null;
        try {
            String requestId = UUID.randomUUID().toString();
            String responseBody = HttpUtils.sendPost(requestId, apiUrl, requestBody);
            responseObj = JSON.parseObject(responseBody);
        } catch (Exception e) {
            log.error("[文档对比] 算法接口请求失败：{}", e.getMessage());
        }
        JSONArray algoResult = responseObj.getJSONArray("result");
        boolean hasResult = Objects.nonNull(responseObj) && CollectionUtil.isNotEmpty(algoResult);
        Assert.isTrue(hasResult, "[文档对比] 算法返回为空");
        JSONObject jsonObject = algoResult.getJSONObject(0);
        JSONArray text1JsonArray = jsonObject.getJSONArray("text1");
        JSONArray text2JsonArray = jsonObject.getJSONArray("text2");
        List<WriteCompareDocResponse.AlgoCompareDocResult> test1AlgoCompareDocResultList = parseAlgoCompareDocResultList(text1JsonArray);
        List<WriteCompareDocResponse.AlgoCompareDocResult> test2AlgoCompareDocResultList = parseAlgoCompareDocResultList(text2JsonArray);
        response.setSourceText(test1AlgoCompareDocResultList);
        response.setTargetText(test2AlgoCompareDocResultList);

        // mysql 处理
        this.saveAlgoDocCompareResult(docRequest, response);

        return response;
    }

    /**
     * 算法结果转换
     *
     * @param jsonArray
     * @return
     */
    private List<WriteCompareDocResponse.AlgoCompareDocResult> parseAlgoCompareDocResultList(JSONArray jsonArray) {
        List<WriteCompareDocResponse.AlgoCompareDocResult> testAlgoCompareDocResultList = Lists.newArrayList();
        WriteCompareDocResponse.AlgoCompareDocResult testAlgoCompareDocResult;
        for (int i = 0, length = jsonArray.size(); i < length; i++) {
            JSONObject text = jsonArray.getJSONObject(i);
            testAlgoCompareDocResult = new WriteCompareDocResponse.AlgoCompareDocResult();
            testAlgoCompareDocResult.setText(text.getString("text"))
                    .setCategory(text.getInteger("category"))
                    .setId(text.getString("id"));
            testAlgoCompareDocResultList.add(testAlgoCompareDocResult);
        }
        return testAlgoCompareDocResultList;
    }

    /**
     * 将id转化为正文
     *
     * @param id
     * @param type
     * @return
     */
    private Map<String, Object> parseContentById(Long id, Integer type) {
        Map<String, Object> dataMap = Maps.newHashMap();
        if (type.equals(DocTypeEnum.WRITE_MY_DOC.getCode())) {
            WriteDoc writeDoc = writeDocService.getById(id);
            Assert.notNull(writeDoc, "根据id查询我的文档为空");
            String content = writeDoc.getContent();
            String title = writeDoc.getTitle();
            boolean hasContentTitle = StringUtils.isNotBlank(content) && StringUtils.isNotBlank(title);
            Assert.isTrue(hasContentTitle, "我的文档 正文和标题不能为空");
            dataMap.put("content", content);
            dataMap.put("title", title);
        }
        if (type.equals(DocTypeEnum.WRITE_MATERIAL.getCode())) {
            WriteMaterial writeMaterial = writeMaterialService.getById(id);
            Assert.notNull(writeMaterial, "根据id查询素材库为空");
            String content = writeMaterial.getMaterialContent();
            String title = writeMaterial.getFileName();
            boolean hasContentTitle = StringUtils.isNotBlank(content) && StringUtils.isNotBlank(title);
            Assert.isTrue(hasContentTitle, "素材库 正文和标题不能为空");
            dataMap.put("content", content);
            dataMap.put("title", title);
        }
        if (type.equals(DocTypeEnum.WRITE_ARTICLE.getCode())) {
            WriteArticle writeArticle = writeArticleService.getById(id);
            Assert.notNull(writeArticle, "根据id查询范文库为空");
            String content = writeArticle.getArticleContent();
            String title = writeArticle.getArticleTitle();
            boolean hasContentTitle = StringUtils.isNotBlank(content) && StringUtils.isNotBlank(title);
            Assert.isTrue(hasContentTitle, "范文库 正文和标题不能为空");
            dataMap.put("content", content);
            dataMap.put("title", title);
        }
        if (type.equals(DocTypeEnum.WRITE_LOCAL.getCode())) {
            FileParserResultDTO parserResult = fileParserService.getResultByFileId(id);
            Assert.notNull(parserResult, "根据id查询本地上传 文件识别结果接口为空");
            String content = parserResult.getMd_content();
            String title = parserResult.getFileName();
            boolean hasContentTitle = StringUtils.isNotBlank(content) && StringUtils.isNotBlank(title);
            Assert.isTrue(hasContentTitle, "本地上传 正文和标题不能为空");
            dataMap.put("content", content);
            dataMap.put("title", title);
        }
        return dataMap;
    }

    /**
     * 文档对比结果
     *
     * @param docRequest
     * @param docResponse
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveAlgoDocCompareResult(WriteCompareDocRequest docRequest, WriteCompareDocResponse docResponse) {
        WriteDocCompare writeDocCompare = new WriteDocCompare();
        writeDocCompare.setTitle(docResponse.getSourceFileName() + "--" + docResponse.getTargetFileName());
        writeDocCompare.setSourceId(docRequest.getSourceDoc().getId());
        writeDocCompare.setSourceType(docRequest.getSourceDoc().getType());
        writeDocCompare.setTargetId(docRequest.getTargetDoc().getId());
        writeDocCompare.setTargetType(docRequest.getTargetDoc().getType());
        writeDocCompare.setAlgoResult(JSONObject.toJSONString(docResponse));
        writeDocCompareService.save(writeDocCompare);
    }

    /**
     * 去除html标签 保留换行
     *
     * @param html
     * @return
     */
    private String jsoupParseWithLineBreak(String html) {
        Document doc = Jsoup.parse(html);
        doc.outputSettings(new Document.OutputSettings().prettyPrint(false));
        doc.select("br, p, div").forEach(el -> el.after("\\n"));
        String plainText = doc.text().replace("\\n", "\n");
        if (!plainText.contains("\n")) {
            return html;
        }
        return plainText;
    }


}