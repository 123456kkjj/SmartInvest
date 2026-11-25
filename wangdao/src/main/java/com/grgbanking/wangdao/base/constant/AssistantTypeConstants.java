package com.grgbanking.wangdao.base.constant;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 设备类型枚举
 * @author futikang
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public enum AssistantTypeConstants {
    /**
     *
     */
    INDEPENDENT (1, "独立应用"),
    AGGREGATE (2, "集合应用"),
    SUBSET(3, "子集应用"),
    ;

    private Integer value;
    private String name;

    public boolean equalsValue(Integer value){
        if (value == null) {
            return false;
        }
        return value.equals(this.value);
    }

    public static AssistantTypeConstants valueOf(int code) {
        return Arrays.stream(values())
                .filter(constant -> constant.value == code)
                .findFirst().orElse(null);
    }

    public static AssistantTypeConstants nameOf(String name) {
        return Arrays.stream(values())
                .filter(constant -> constant.name.equals(name))
                .findFirst().orElse(null);
    }
}
