package com.grgbanking.wangdao.base.constant;

/**
 * @author huangliwen
 * @date 2025/6/3 15:29
 * @description: 公文写作业务常量
 */
public class WriteBizConstants {


    /**
     * 写作类型：
     * 1-金句
     * 2-范文
     * 3-模板
     */
    public static final int TYPE_SENTENCE = 1;
    public static final int TYPE_ARTICLE = 2;
    public static final int TYPE_TEMPLATE = 3;


    /**
     * 根节点ID
     */
    public static final Long ROOT = -1L;

    /**
     * 文档解析结果类型常量
     */
    public static final String MARKDOWN = "md_content";
    public static final String HTML = "html_content";
}
