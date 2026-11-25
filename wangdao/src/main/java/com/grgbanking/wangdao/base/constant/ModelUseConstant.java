package com.grgbanking.wangdao.base.constant;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 模型用途
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public enum ModelUseConstant {
    QUESTION(1, "提问"),
    JUMP_PAGE(2, "页面")
    ;

    private Integer value;
    private String name;

    public boolean equalsValue(Integer value){
        if (value == null) {
            return false;
        }
        return value.equals(this.value);
    }

    public static ModelUseConstant valueOf(int code) {
        return Arrays.stream(values())
                .filter(constant -> constant.value == code)
                .findFirst().orElse(null);
    }

    public static ModelUseConstant nameOf(String name) {
        return Arrays.stream(values())
                .filter(constant -> constant.name.equals(name))
                .findFirst().orElse(null);
    }
}
