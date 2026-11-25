package com.grgbanking.wangdao.domain.param.model;

/**
 * @author huangliwen
 * @date 2025/6/11 15:02
 * @description: Token使用信息
 */
public class GrgTokenUsage {

    /**
     * token总数
     */
    private Integer totalTokens;

    /**
     * 问题token数
     */
    private Integer promptTokens;

    /**
     * 完成token数
     */
    private Integer completionTokens;

}
