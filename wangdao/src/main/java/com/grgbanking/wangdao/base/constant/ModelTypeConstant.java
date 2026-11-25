package com.grgbanking.wangdao.base.constant;

import com.grgbanking.wangdao.service.builder.IChatRequestBuilder;
import com.grgbanking.wangdao.service.builder.impl.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 设备类型枚举
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public enum ModelTypeConstant {
    AI(1, "AI助手", new AIRequestBuilder()),
    COMMON(2, "通用大模型", new CommonRequestBuilder(5)),
    BANK(3, "银行智能客服", new BankRequestBuilder()),
    GUOZI(4, "国资AI助手", new GuoZiRequestBuilder()),
    LEGAL(5, "法务风控助手", new LegalRequestBuilder(10)),
    WRITE(6, "智能写作助手", null),
    GI(7, "GI智能问答助手", new GIRequestBuilder()),
    THINK(8, "通用大模型(思考)", new ThinkRequestBuilder(10)),
    CIVIL(9, "民政救助助手", new CivilRequestBuilder(10)),
    ;

    private Integer value;
    private String name;
    private IChatRequestBuilder requestBuilder;

    public boolean equalsValue(Integer value){
        if (value == null) {
            return false;
        }
        return value.equals(this.value);
    }

    public static ModelTypeConstant valueOf(int code) {
        return Arrays.stream(values())
                .filter(constant -> constant.value == code)
                .findFirst().orElse(null);
    }

    public static ModelTypeConstant nameOf(String name) {
        return Arrays.stream(values())
                .filter(constant -> constant.name.equals(name))
                .findFirst().orElse(null);
    }
}
