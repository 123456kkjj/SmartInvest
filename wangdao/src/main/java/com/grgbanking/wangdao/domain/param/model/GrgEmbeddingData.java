package com.grgbanking.wangdao.domain.param.model;

import lombok.Data;

import java.util.List;

/**
 * @author huangliwen
 * @date 2025/6/11 15:10
 * @description: 向量Embedding数据
 */
@Data
public class GrgEmbeddingData {

    /**
     * 序号
     */
    private Integer index;

    /**
     * 向量值
     */
    private List<Float> embedding;

}
