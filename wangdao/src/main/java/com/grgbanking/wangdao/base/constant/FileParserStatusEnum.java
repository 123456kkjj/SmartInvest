package com.grgbanking.wangdao.base.constant;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 文件解析状态类型
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public enum FileParserStatusEnum {
    RUNNING(0, "解析中"),
    SUCCESS(1, "成功"),
    FAILED(2, "失败"),
    CANCEL(3, "取消")
    ;

    private Integer value;
    private String name;

    public boolean equalsValue(Integer value){
        if (value == null) {
            return false;
        }
        return value.equals(this.value);
    }

    public static FileParserStatusEnum valueOf(int code) {
        return Arrays.stream(values())
                .filter(constant -> constant.value == code)
                .findFirst().orElse(null);
    }
}
