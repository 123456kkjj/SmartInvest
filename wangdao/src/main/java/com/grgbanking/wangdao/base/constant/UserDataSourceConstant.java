package com.grgbanking.wangdao.base.constant;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 用户数据来源
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public enum UserDataSourceConstant {
    PC(1, "PC"),
    WECHAT(2, "wechat"),
    COP(3, "COP"),
    OA(4, "OA"),
    HUB(5, "HUB"),
    ;

    private Integer value;
    private String name;

    public boolean equalsValue(Integer value){
        if (value == null) {
            return false;
        }
        return value.equals(this.value);
    }

    public static UserDataSourceConstant valueOf(int code) {
        return Arrays.stream(values())
                .filter(constant -> constant.value == code)
                .findFirst().orElse(null);
    }

    public static UserDataSourceConstant nameOf(String name) {
        return Arrays.stream(values())
                .filter(constant -> constant.name.equals(name))
                .findFirst().orElse(null);
    }
}
