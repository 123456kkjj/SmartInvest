package com.grgbanking.wangdao.base.constant;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author ljh
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public enum WatermarkTypeEnum {
    //水印类型 0-不使用水印 1-系统默认 2-文字水印
    NULL(0, "不使用水印"),
    DEFAULT(1, "系统默认"),
    TEXT(2, "文字水印"),
    ;

    private final Integer code;
    private final String desc;
}
