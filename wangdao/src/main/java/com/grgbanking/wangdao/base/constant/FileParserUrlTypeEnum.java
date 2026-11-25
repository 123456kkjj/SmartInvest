package com.grgbanking.wangdao.base.constant;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 文件解析URL类型
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public enum FileParserUrlTypeEnum {
    URL(0, "文件URL"),
    LOCAL(1, "本地文件"),
    BASE64(2, "base64"),
    STREAM(3, "stream"),
    ;

    private Integer value;
    private String name;

    public boolean equalsValue(Integer value){
        if (value == null) {
            return false;
        }
        return value.equals(this.value);
    }

    public static FileParserUrlTypeEnum valueOf(int code) {
        return Arrays.stream(values())
                .filter(constant -> constant.value == code)
                .findFirst().orElse(null);
    }

    public static FileParserUrlTypeEnum nameOf(String name) {
        return Arrays.stream(values())
                .filter(constant -> constant.name.equals(name))
                .findFirst().orElse(null);
    }
}
