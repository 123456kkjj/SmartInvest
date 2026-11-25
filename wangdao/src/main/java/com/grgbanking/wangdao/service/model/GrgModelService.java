package com.grgbanking.wangdao.service.model;

import com.grgbanking.wangdao.domain.param.model.GrgEmbeddingResult;
import com.grgbanking.wangdao.domain.param.model.GrgRerankResult;

import java.util.List;

/**
 * @author huangliwen
 * @date 2025/6/11 14:51
 * @description: 模型服务接口
 */
public interface GrgModelService {



    /**
     * 提取文本特征向量
     *
     * @param modelName 嵌入型模型名称
     * @param input            输入文本
     * @return
     */
    GrgEmbeddingResult embedding(String modelName, List<String> input);

    /**
     * 重排序
     *
     * @param rerankModelId 重排序模型ID
     * @param query         查询文本
     * @param documents     需要重排序的文本
     * @return
     */
    GrgRerankResult rerank(String modelName, String query, List<String> documents);




}
