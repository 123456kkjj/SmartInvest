package com.grgbanking.wangdao.base.constant;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 公文写作文档来源
 * @author futikang
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public enum WriteDocSourceConstants {
    /**
     *
     */
    AI (1, "AI生成"),
    UPLOAD (2, "文件上传")
    ;

    private Integer value;
    private String name;

    public boolean equalsValue(Integer value){
        if (value == null) {
            return false;
        }
        return value.equals(this.value);
    }

    public static WriteDocSourceConstants valueOf(int code) {
        return Arrays.stream(values())
                .filter(constant -> constant.value == code)
                .findFirst().orElse(null);
    }

    public static WriteDocSourceConstants nameOf(String name) {
        return Arrays.stream(values())
                .filter(constant -> constant.name.equals(name))
                .findFirst().orElse(null);
    }
}
