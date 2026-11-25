package com.grgbanking.wangdao.base.constant;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 公文写作文档转换标识
 * @author futikang
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public enum WriteDocParserConstants {
    /**
     *
     */
    NO (0, "未转换"),
    YES (1, "已转换")
    ;

    private Integer value;
    private String name;

    public boolean equalsValue(Integer value){
        if (value == null) {
            return false;
        }
        return value.equals(this.value);
    }

    public static WriteDocParserConstants valueOf(int code) {
        return Arrays.stream(values())
                .filter(constant -> constant.value == code)
                .findFirst().orElse(null);
    }

    public static WriteDocParserConstants nameOf(String name) {
        return Arrays.stream(values())
                .filter(constant -> constant.name.equals(name))
                .findFirst().orElse(null);
    }
}
