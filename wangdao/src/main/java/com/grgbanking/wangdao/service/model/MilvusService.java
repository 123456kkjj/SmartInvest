package com.grgbanking.wangdao.service.model;


import com.alibaba.fastjson.JSONObject;
import io.milvus.v2.service.collection.request.CreateCollectionReq;
import io.milvus.v2.service.collection.request.HasCollectionReq;
import io.milvus.v2.service.vector.response.SearchResp;
import org.apache.poi.ss.formula.functions.T;

import java.util.List;

/**
 * @author huangliwen
 * @date 2025/6/12 14:57
 * @description: 向量操作服务类
 */
public interface MilvusService {

    /**
     * 插入向量
     * @param collectionName 集合名称
     * @param dataList 向量数据列表
     * @return 插入结果
     */
    public boolean insert(String collectionName, List<JSONObject> dataList);


    /**
     * 修改向量
     * 1、如果 id 主键存在集合中，数据会覆盖
     * 2、如果 id 主键不在集合中，数据会插入
     * @param collectionName 集合名称
     * @param vector 向量
     */
    public boolean upsert(String collectionName, List<JSONObject> dataList);


    /**
     * 删除向量
     * @param collectionName 集合名称
     * @param ids 向量 id 列表
     * @return 删除结果
     */
    public boolean delete(String collectionName, List<Object> ids);


    /**
     * 查询向量
     * @param collectionName 集合名称
     * @param vector 向量
     * @param topK 向量搜索结果数
     * @return 向量搜索结果
     */
    public List<List<SearchResp.SearchResult>> search(String collectionName, List<Float> vector, int topK);

    boolean hasCollection(String collectionName);

    void createCollection(CreateCollectionReq req);
}
