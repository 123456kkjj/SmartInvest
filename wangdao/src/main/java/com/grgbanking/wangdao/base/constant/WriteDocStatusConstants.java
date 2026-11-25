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
public enum WriteDocStatusConstants {
    /**
     *
     */
    DISABLED (0, "未就绪"),
    SAVE_SUMMARY (10, "摘要已保存"),
    SAVE_OUTLINE (20, "大纲已保存"),
    SAVE_REFERENCE (30, "参考文件已保存"),
    READY (100, "已就绪")
    ;

    private Integer value;
    private String name;

    public boolean equalsValue(Integer value){
        if (value == null) {
            return false;
        }
        return value.equals(this.value);
    }

    public static WriteDocStatusConstants valueOf(int code) {
        return Arrays.stream(values())
                .filter(constant -> constant.value == code)
                .findFirst().orElse(null);
    }

    public static WriteDocStatusConstants nameOf(String name) {
        return Arrays.stream(values())
                .filter(constant -> constant.name.equals(name))
                .findFirst().orElse(null);
    }
}
