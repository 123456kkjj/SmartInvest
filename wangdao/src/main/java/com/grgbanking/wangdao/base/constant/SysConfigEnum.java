package com.grgbanking.wangdao.base.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 系统参数配置枚举
 *
 */
@Getter
@AllArgsConstructor
public enum SysConfigEnum {

    SYSTEM_PARSER_ASYNC_URL("system_parser_async_url", "系统-文件识别异步接口"),
    SYSTEM_PARSER_CALLBACK_URL("system_parser_callback_url", "系统-文件识别回调接口"),

    AI_WRITE_SUMMARY_URL("ai_write_summary_url", "公文写作-摘要生成接口"),
    AI_WRITE_OUTLINE_URL("ai_write_outline_url", "公文写作-大纲生成接口"),
    AI_WRITE_ARTICLE_URL("ai_write_article_url", "公文写作-文章生成接口"),
    AI_WRITE_MODIFY_URL("ai_write_modify_url", "公文写作-文章润色接口"),
    AI_WRITE_CHAT_URL("ai_write_chat_url", "公文写作-AI助手接口"),
    AI_WRITE_PROOFREAD_URL("ai_write_proofread_url", "公文写作-文章校对接口"),
    AI_WRITE_WORDS_URL("ai_write_words_url", "公文写作-字数统计接口"),
    AI_WRITE_COMPARE_URL("ai_write_compare_url", "公文写作-文档对比"),
    AI_WRITE_TEMPLATE_PARSING_URL("ai_write_template_parsing_url", "公文写作-素材模板解析"),
    AI_WRITE_TEMPLATE_MATCH_URL("ai_write_template_match_url", "公文写作-基于模板写作"),
    AI_WRITE_KEYWORDS_GENERATE_URL("ai_write_keywords_generate_url", "公文写作-关键词生成"),
    AI_WRITE_TEMPLATE_DOC2HTML_URL("ai_write_template_doc2html_url", "公文写作-模板doc转html接口"),
    AI_DOC_PARSE_MODE("ai_doc_parse_mode", "文档解析模式"),
    AI_WRITE_SENTENCE_MERGE("ai_write_sentence_merge", "公文写作-金句灵感融合接口"),
    KB_DIFY_API_URL("kb_dify_api_url", "知识库-Dify API地址"),
    KB_DIFY_API_KEY("kb_dify_api_key", "知识库-Dify API Key"),
    KB_DIFY_DATASET_ID("kb_dify_dataset_id", "知识库-Dify知识库ID"),
    ;

    public static final List<String> ARRAYS = Arrays.stream(values()).map(SysConfigEnum::getCode).collect(Collectors.toList());

    /**
     * 编码
     */
    private final String code;
    /**
     * 备注
     */
    private final String remark;

}
