package com.grgbanking.wangdao.base.constant;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 文件解析URL类型
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public enum FileParserContentTypeEnum {
    MD_CONTENT( "md_content"),
    HTML_CONTENT( "html_content"),
    ALL( "all"),
    ;

    private String value;

    public boolean equalsValue(String value){
        if (value == null) {
            return false;
        }
        return value.equals(this.value);
    }
}
