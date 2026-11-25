package com.grgbanking.wangdao.domain.param.model;

import lombok.Data;

/**
 * @author huangliwen
 * @date 2025/6/11 15:03
 * @description: 重排序数据
 */

@Data
public class GrgRerankData {

    /**
     * 序号
     */
    private Integer index;

    /**
     * 相关性得分
     */
    private Float relevanceScore;

}
