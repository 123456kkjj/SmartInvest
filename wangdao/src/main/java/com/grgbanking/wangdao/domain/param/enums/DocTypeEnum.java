package com.grgbanking.wangdao.domain.param.enums;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * @author lin
 * @date 2025-06-18
 * @describe 文档类型
 */
@Getter
@AllArgsConstructor
public enum DocTypeEnum {

    /**
     * 我的文档
     */
    WRITE_MY_DOC(1,"我的文档"),
    /**
     * 素材库
     */
    WRITE_MATERIAL(2,"素材库"),
    /**
     * 范文库
     */
    WRITE_ARTICLE(3,"范文库"),
    /**
     * 本地上传
     */
    WRITE_LOCAL(4,"本地上传"),
    /**
     * 智能推荐
     */
    ARTICLE_RECOMMEND(5,"范文推荐")
    ;

    private final Integer code;
    private final String text;

    public static final int[] ARRAYS = Arrays.stream(values()).mapToInt(DocTypeEnum::getCode).toArray();




    public boolean equalsValue(Integer value){
        if (value == null) {
            return false;
        }
        return value.equals(this.code);
    }

    public static DocTypeEnum valueOf(int code) {
        return Arrays.stream(values())
                .filter(constant -> constant.code == code)
                .findFirst().orElse(null);
    }

    public static DocTypeEnum nameOf(String name) {
        return Arrays.stream(values())
                .filter(constant -> constant.text.equals(name))
                .findFirst().orElse(null);
    }

}
