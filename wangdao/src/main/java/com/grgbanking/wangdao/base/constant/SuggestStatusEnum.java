package com.grgbanking.wangdao.base.constant;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author zting5
 * @description
 * @date 2024/8/7 15:34
 * @since
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public enum SuggestStatusEnum {

    PASS(0, "通过"),
    SUSPECT(1, "嫌疑"),
    NO_PASS(2, "不通过"),
    ;

    private final Integer code;
    private final String desc;

}