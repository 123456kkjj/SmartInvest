package com.grgbanking.wangdao.service.kb;

import cn.hutool.core.io.resource.BytesResource;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.grgbanking.wangdao.base.constant.SysConfigEnum;
import com.grgbanking.wangdao.mapper.SysConfigMapper;
import com.grgbanking.wangdao.domain.model.SysConfig;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import  java.util.Objects;

/**
 * Dify 知识库 API 客户端
 *
 * @author wuzefan
 * @date 2026-09-08
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DifyKnowledgeClient {

    /** 文档元数据字段名：存本地节点id，检索时据此过滤选定文件 */
    public static final String METADATA_FIELD_NAME = "kb_node_id";

    private static final int TIMEOUT = 120000;

    /** 元数据字段id缓存（字段全局唯一，获取一次后缓存） */
    private volatile String cachedMetadataFieldId;

    private final SysConfigMapper sysConfigMapper;

    /**
     * 获取知识库ID（未配置时自动创建并回写）
     */
    public synchronized String getDatasetId() {
        String datasetId = sysConfigMapper.getValueByCode(SysConfigEnum.KB_DIFY_DATASET_ID.getCode());
        if (StrUtil.isNotBlank(datasetId)) {
            return datasetId;
        }
        datasetId = createDataset("wangdao-knowledge-base");
        sysConfigMapper.update(null, Wrappers.<SysConfig>lambdaUpdate()
                .eq(SysConfig::getParamCode, SysConfigEnum.KB_DIFY_DATASET_ID.getCode())
                .set(SysConfig::getParamValue, datasetId));
        return datasetId;
    }

    /**
     * 创建空知识库 POST /datasets
     */
    public String createDataset(String name) {
        JSONObject body = new JSONObject();
        body.put("name", name);
        body.put("description", "悟道写作知识库");
        body.put("indexing_technique", "high_quality");
        body.put("permission", "only_me");
        JSONObject resp = doPost(baseUrl() + "/datasets", body);
        return resp.getString("id");
    }

    /**
     * 从文件创建文档 POST /datasets/{dataset_id}/document/create-by-file
     */
    public DifyDocCreateResult createDocumentByFile(String datasetId, String fileName, byte[] fileBytes) {
        JSONObject processRule = new JSONObject();
        processRule.put("mode", "automatic");
        JSONObject data = new JSONObject();
        data.put("indexing_technique", "high_quality");
        data.put("doc_form", "text_model");
        data.put("process_rule", processRule);

        String url = baseUrl() + "/datasets/" + datasetId + "/document/create-by-file";
        log.info("[知识库-Dify] {} ===> {}", fileName, url);
        try (HttpResponse response = HttpRequest.post(url)
                .header("Authorization", "Bearer " + apiKey())
                .form("file", new BytesResource(fileBytes, fileName))
                .form("data", data.toJSONString())
                .timeout(TIMEOUT)
                .execute()) {
            Assert.isTrue(response.isOk(), "Dify创建文档失败：" + response.body());
            JSONObject resp = JSON.parseObject(response.body());
            DifyDocCreateResult result = new DifyDocCreateResult();
            result.setDocId(resp.getJSONObject("document").getString("id"));
            result.setBatch(resp.getString("batch"));
            return result;
        }
    }

    /**
     * 获取文档嵌入状态 GET /datasets/{dataset_id}/documents/{batch}/indexing-status
     */
    public List<JSONObject> getIndexingStatus(String datasetId, String batch) {
        String url = baseUrl() + "/datasets/" + datasetId + "/documents/" + batch + "/indexing-status";
        try (HttpResponse response = HttpRequest.get(url)
                .header("Authorization", "Bearer " + apiKey())
                .timeout(TIMEOUT)
                .execute()) {
            Assert.isTrue(response.isOk(), "Dify查询索引状态失败：" + response.body());
            JSONArray arr = JSON.parseObject(response.body()).getJSONArray("data");
            return arr == null ? java.util.Collections.emptyList() : arr.toJavaList(JSONObject.class);
        }
    }

    /**
     * 删除文档 DELETE /datasets/{dataset_id}/documents/{document_id}
     */
    public void deleteDocument(String datasetId, String docId) {
        String url = baseUrl() + "/datasets/" + datasetId + "/documents/" + docId;
        try (HttpResponse response = HttpRequest.delete(url)
                .header("Authorization", "Bearer " + apiKey())
                .timeout(TIMEOUT)
                .execute()) {
            Assert.isTrue(response.isOk(), "Dify删除文档失败：" + response.body());
        }
    }

    /**
     * 检索分段 POST /datasets/{dataset_id}/retrieve
     */
    public JSONObject retrieve(String datasetId, JSONObject body) {
        return doPost(baseUrl() + "/datasets/" + datasetId + "/retrieve", body);
    }

    /**
     * 确保元数据字段存在，返回字段id
     */
    public String ensureMetadataField(String datasetId) {
        if (StrUtil.isNotBlank(cachedMetadataFieldId)) {
            return cachedMetadataFieldId;
        }
        synchronized (this) {
            if (StrUtil.isNotBlank(cachedMetadataFieldId)) {
                return cachedMetadataFieldId;
            }
            String fieldId = listMetadataFieldId(datasetId);
            if (StrUtil.isBlank(fieldId)) {
                JSONObject body = new JSONObject();
                body.put("type", "string");
                body.put("name", METADATA_FIELD_NAME);
                try {
                    fieldId = doPost(baseUrl() + "/datasets/" + datasetId + "/metadata", body).getString("id");
                } catch (Exception e) {
                    // 并发场景下字段可能已被创建，重新查询兜底
                    log.warn("[知识库-Dify] 创建元数据字段异常，尝试重新查询：{}", e.getMessage());
                    fieldId = listMetadataFieldId(datasetId);
                    Assert.notBlank(fieldId, "创建元数据字段失败：" + e.getMessage());
                }
            }
            cachedMetadataFieldId = fieldId;
            return cachedMetadataFieldId;
        }
    }

    /**
     * 查询元数据字段列表，返回指定字段id（响应结构为 doc_metadata 数组）
     */
    private String listMetadataFieldId(String datasetId) {
        String url = baseUrl() + "/datasets/" + datasetId + "/metadata";
        try (HttpResponse response = HttpRequest.get(url)
                .header("Authorization", "Bearer " + apiKey())
                .timeout(TIMEOUT)
                .execute()) {
            if (!response.isOk()) {
                log.error("[知识库-Dify] 查询元数据字段失败：{}", response.body());
                return null;
            }
            JSONObject resp = JSON.parseObject(response.body());
            JSONArray arr = resp.getJSONArray("doc_metadata");
            if (Objects.isNull(arr)) {
                arr = resp.getJSONArray("data");
            }
            if (Objects.isNull(arr)) {
                return null;
            }
            for (int i = 0; i < arr.size(); i++) {
                JSONObject item = arr.getJSONObject(i);
                if (METADATA_FIELD_NAME.equals(item.getString("name"))) {
                    return item.getString("id");
                }
            }
            return null;
        }
    }

    /**
     * 更新文档元数据（写入本地节点id）
     */
    public void updateDocumentMetadata(String datasetId, String docId, String fieldId, String value) {
        JSONObject field = new JSONObject();
        field.put("id", fieldId);
        field.put("name", METADATA_FIELD_NAME);
        field.put("value", value);

        JSONArray metadataList = new JSONArray();
        metadataList.add(field);

        JSONObject operation = new JSONObject();
        operation.put("document_id", docId);
        operation.put("metadata_list", metadataList);

        JSONArray operationData = new JSONArray();
        operationData.add(operation);

        JSONObject body = new JSONObject();
        body.put("operation_data", operationData);
        doPost(baseUrl() + "/datasets/" + datasetId + "/documents/metadata", body);
    }

    private JSONObject doPost(String url, JSONObject body) {
        log.info("[知识库-Dify] POST {} \n{}", url, body);
        try (HttpResponse response = HttpRequest.post(url)
                .header("Authorization", "Bearer " + apiKey())
                .header("Content-Type", "application/json")
                .body(body.toJSONString())
                .timeout(TIMEOUT)
                .execute()) {
            Assert.isTrue(response.isOk(), "Dify接口调用失败：" + response.body());
            return JSON.parseObject(response.body());
        }
    }

    private String baseUrl() {
        String url = sysConfigMapper.getValueByCode(SysConfigEnum.KB_DIFY_API_URL.getCode());
        Assert.notBlank(url, "知识库Dify API地址未配置");
        return StrUtil.removeSuffix(url, "/");
    }

    private String apiKey() {
        String key = sysConfigMapper.getValueByCode(SysConfigEnum.KB_DIFY_API_KEY.getCode());
        Assert.notBlank(key, "知识库Dify API Key未配置");
        return key;
    }

    @Data
    public static class DifyDocCreateResult {
        private String docId;
        private String batch;
    }
}