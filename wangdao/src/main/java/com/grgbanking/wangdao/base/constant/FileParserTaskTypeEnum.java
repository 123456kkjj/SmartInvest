package com.grgbanking.wangdao.base.constant;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 文件解析任务类型
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public enum FileParserTaskTypeEnum {
    COMMON(0, "COMMON"),
    MATERIAL(1, "MATERIAL"),
    ;

    private Integer value;
    private String name;

    public boolean equalsValue(Integer value){
        if (value == null) {
            return false;
        }
        return value.equals(this.value);
    }

    public static FileParserTaskTypeEnum valueOf(int code) {
        return Arrays.stream(values())
                .filter(constant -> constant.value == code)
                .findFirst().orElse(null);
    }

    public static FileParserTaskTypeEnum nameOf(String name) {
        return Arrays.stream(values())
                .filter(constant -> constant.name.equals(name))
                .findFirst().orElse(null);
    }
}
