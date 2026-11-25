package com.grgbanking.wangdao.domain.param.model;

import lombok.Data;

import java.util.List;

/**
 * @author huangliwen
 * @date 2025/6/11 15:10
 * @description: 向量Embedding结果
 */


@Data
public class GrgEmbeddingResult {

    /**
     * embedding信息
     */
    private List<GrgEmbeddingData> data;

    /**
     * token统计信息
     */
    private GrgTokenUsage usage;

}
