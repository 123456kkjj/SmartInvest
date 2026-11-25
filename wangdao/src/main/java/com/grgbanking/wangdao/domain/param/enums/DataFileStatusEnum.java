package com.grgbanking.wangdao.domain.param.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * @author lin
 * @date 2025-06-18
 * @describe 文件解析状态
 */
@Getter
@AllArgsConstructor
public enum DataFileStatusEnum  {

    /**
     * 解析中
     */
    PARSING(1,"解析中"),
    /**
     * 失败
     */
    FAILED(2,"失败"),
    /**
     * 已完成
     */
    COMPLETED(3,"已完成");

    private final Integer status;
    private final String text;

    public static final int[] ARRAYS = Arrays.stream(values()).mapToInt(DataFileStatusEnum::getStatus).toArray();




    public boolean equalsValue(Integer value){
        if (value == null) {
            return false;
        }
        return value.equals(this.status);
    }

    public static DataFileStatusEnum valueOf(int code) {
        return Arrays.stream(values())
                .filter(constant -> constant.status == code)
                .findFirst().orElse(null);
    }

    public static DataFileStatusEnum nameOf(String name) {
        return Arrays.stream(values())
                .filter(constant -> constant.text.equals(name))
                .findFirst().orElse(null);
    }

}
