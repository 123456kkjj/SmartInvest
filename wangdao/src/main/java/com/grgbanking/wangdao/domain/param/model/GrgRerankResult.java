package com.grgbanking.wangdao.domain.param.model;

import lombok.Data;

import java.util.List;

/**
 * @author huangliwen
 * @date 2025/6/11 15:02
 * @description: 重排序结果
 */

@Data
public class GrgRerankResult {

    /**
     * rerank信息
     */
    private List<GrgRerankData> results;

    /**
     * token统计信息
     */
    private GrgTokenUsage usage;

}
