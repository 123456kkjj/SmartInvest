package com.grgbanking.wangdao.base.constant;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 微信登录状态
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public enum WechatLoginStatusConstant {
    NO_APPLY(0, "未申请"),
    AUDITING(1, "审核中"),
    PASSED(2, "审核已通过"),
    NO_PASS(3, "审核不通过")
    ;

    private Integer value;
    private String name;

    public boolean equalsValue(Integer value){
        if (value == null) {
            return false;
        }
        return value.equals(this.value);
    }

    public static WechatLoginStatusConstant valueOf(int code) {
        return Arrays.stream(values())
                .filter(constant -> constant.value == code)
                .findFirst().orElse(null);
    }

    public static WechatLoginStatusConstant nameOf(String name) {
        return Arrays.stream(values())
                .filter(constant -> constant.name.equals(name))
                .findFirst().orElse(null);
    }
}
