package com.grgbanking.wangdao.service.model.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.grgbanking.wangdao.base.exception.BaseException;
import com.grgbanking.wangdao.service.model.MilvusService;
import io.milvus.v2.client.MilvusClientV2;
import io.milvus.v2.service.collection.request.CreateCollectionReq;
import io.milvus.v2.service.collection.request.HasCollectionReq;
import io.milvus.v2.service.vector.request.DeleteReq;
import io.milvus.v2.service.vector.request.InsertReq;
import io.milvus.v2.service.vector.request.SearchReq;
import io.milvus.v2.service.vector.request.UpsertReq;
import io.milvus.v2.service.vector.response.InsertResp;
import io.milvus.v2.service.vector.response.SearchResp;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * @author huangliwen
 * @date 2025/6/12 15:02
 * @description:
 */
@Service
@Slf4j
public class MilvusSentenceImpl implements MilvusService {

    /**
     * Milvus客户端，启动时连接失败则Bean不注册，required=false保证注入不失败
     */
    @Autowired(required = false)
    private MilvusClientV2 milvusClient;

    /**
     * Milvus客户端是否可用（启动时连接失败会为null）
     */
    private boolean clientAvailable() {
        if (milvusClient == null) {
            log.warn("[Milvus] 客户端不可用，跳过本次操作");
            return false;
        }
        return true;
    }

    @Override
    public boolean insert(String collectionName, List<JSONObject> dataList) {
        if (!clientAvailable()) {
            throw new BaseException("向量服务不可用");
        }
        InsertReq insertReq = InsertReq.builder()
                .collectionName(collectionName)
                .data(dataList)
                .build();
        try {
            InsertResp insert = milvusClient.insert(insertReq);
        }catch (Exception e) {
            log.error("[Milvus] 插入数据失败，集合名称：{}，数据信息：{}", insertReq.getCollectionName(), dataList.toString(), e);
            throw new BaseException("插入特征数据失败");
        }
        return true;
    }


    @Override
    public boolean upsert(String collectionName, List<JSONObject> dataList) {
        if (!clientAvailable()) {
            throw new BaseException("向量服务不可用");
        }
        UpsertReq upsertReq = UpsertReq.builder()
                .collectionName(collectionName)
                .data(dataList)
                .build();
        try {
            milvusClient.upsert(upsertReq);
        }catch (Exception e) {
            log.error("[Milvus] 更新数据失败，集合名称：{}，数据信息：{}", upsertReq.getCollectionName(), dataList.toString(), e);
            throw new BaseException("更新特征数据失败");
        }
        return true;
    }

    @Override
    public boolean delete(String collectionName, List<Object> ids) {
        if (!clientAvailable()) {
            return true;
        }
        DeleteReq deleteReq = DeleteReq.builder().collectionName(collectionName).ids(ids).build();
        try {
            milvusClient.delete(deleteReq);
        }catch (Exception e){
            log.error("[Milvus] 删除数据失败，集合名称：{}，数据信息：{}", deleteReq.getCollectionName(), ids.toString(), e);
            throw new BaseException("删除特征数据失败");
        }
        return true;
    }

    @Override
    public List<List<SearchResp.SearchResult>> search(String collectionName, List<Float> vector, int topK) {
        if (!clientAvailable()) {
            return CollectionUtil.newArrayList();
        }
        SearchReq searchReq = SearchReq.builder()
                .collectionName(collectionName)
                .annsField("vectorValue")
                .data(Collections.singletonList(vector))
                .topK(topK)
                .build();
        List<List<SearchResp.SearchResult>> res = CollectionUtil.newArrayList();
        try {
            SearchResp searchResult = milvusClient.search(searchReq);
            res = searchResult.getSearchResults();

        }catch (Exception e) {
            log.error("[Milvus] 搜索数据失败，集合名称：{}，向量信息：{}，topK：{}", searchReq.getCollectionName(), vector.toString(), topK, e);
            throw new BaseException("搜索特征数据失败");
        }
        return res;
    }

    @Override
    public boolean hasCollection(String collectionName) {
        if (!clientAvailable()) {
            return false;
        }
        HasCollectionReq hasCollectionReq = HasCollectionReq.builder()
                .collectionName(collectionName)
                .build();
        return milvusClient.hasCollection(hasCollectionReq);

    }

    @Override
    public void createCollection(CreateCollectionReq req) {
        if (!clientAvailable()) {
            throw new BaseException("向量服务不可用");
        }
        milvusClient.createCollection(req);
    }

}
