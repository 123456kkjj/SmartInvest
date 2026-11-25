package com.grgbanking.wangdao.base.constant;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 应用类型枚举
 * @author Ryan
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public enum AppTypeConstants {
    /**
     *
     */
    WUDAO (1, "悟道"),
    ASSISTANT(2, "助手"),
    BOT(3, "模型"),
    ;

    private Integer value;
    private String name;

    public boolean equalsValue(Integer value){
        if (value == null) {
            return false;
        }
        return value.equals(this.value);
    }

    public static AppTypeConstants valueOf(int code) {
        return Arrays.stream(values())
                .filter(constant -> constant.value == code)
                .findFirst().orElse(null);
    }

    public static AppTypeConstants nameOf(String name) {
        return Arrays.stream(values())
                .filter(constant -> constant.name.equals(name))
                .findFirst().orElse(null);
    }
}
