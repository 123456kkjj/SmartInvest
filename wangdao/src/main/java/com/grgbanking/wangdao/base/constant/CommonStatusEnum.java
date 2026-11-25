package com.grgbanking.wangdao.base.constant;

import cn.hutool.core.util.ObjectUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 通用状态枚举
 *
 */
@Getter
@AllArgsConstructor
public enum CommonStatusEnum {

    ENABLE(0, "正常"),
    DISABLE(1, "停用");

    public static final int[] ARRAYS = Arrays.stream(values()).mapToInt(CommonStatusEnum::getStatus).toArray();

    /**
     * 状态值
     */
    private final Integer status;
    /**
     * 状态名
     */
    private final String name;


    public static boolean isEnable(Integer status) {
        return ObjectUtil.equal(ENABLE.status, status);
    }

    public static boolean isDisable(Integer status) {
        return ObjectUtil.equal(DISABLE.status, status);
    }

}
