package com.grgbanking.wangdao.base.constant;


import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author futikang
 * @version 1.0
 * @date 2025-06-05
 * @description 悟道推荐问题类型
 */
@Getter
@AllArgsConstructor
public enum WDRecommendQuestionTypeConstant {
    //推荐问配置方式（0-无配置 1-调用悟道 2-本地配置 3-调用服务）
    NO_CONFIG       (0, "无配置"),
    CALL_WUDAO      (1, "调用悟道"),
    LOCAL_CONFIG    (2, "本地配置"),
    CALL_SERVICE    (3, "调用服务");

    private Integer code;

    private String desc;

    public static String getDescByCode(Integer code) {
        for (WDRecommendQuestionTypeConstant osEnum : WDRecommendQuestionTypeConstant.values()) {
            if (osEnum.getCode().equals(code)) {
                return osEnum.desc;
            }
        }
        return "";
    }

    public static Integer getCodeByDesc(String desc) {
        for (WDRecommendQuestionTypeConstant osEnum : WDRecommendQuestionTypeConstant.values()) {
            if (osEnum.getDesc().equals(desc)) {
                return osEnum.code;
            }
        }
        return null;
    }
    public static WDRecommendQuestionTypeConstant getByCode(String code) {
        for (WDRecommendQuestionTypeConstant osEnum : WDRecommendQuestionTypeConstant.values()) {
            if (osEnum.getCode().equals(code)) {
                return osEnum;
            }
        }
        return null;
    }
}