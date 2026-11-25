package com.grgbanking.wangdao.wudao.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Copyright (C), 2010-2022, 广州广电运通智能科技有限公司
 * FileName:     StatusEnum
 * Author:       xiaoma
 * Date:         2022/12/19 14:45
 * Description:  状态枚举
 * History:
 * <author>      <time>          <version>          <desc> <br>
 * 作者姓名       修改时间         版本号             描述 <br>
 */

@Getter
@AllArgsConstructor
public enum RecommendQuestionTypeEnum {


    //推荐问配置方式（0-无配置 1-调用悟道 2-本地配置 3-调用服务）
    NO_CONFIG       (0, "无配置"),
    CALL_WUDAO      (1, "调用悟道"),
    LOCAL_CONFIG    (2, "本地配置"),
    CALL_SERVICE    (3, "调用服务");

    private Integer code;

    private String desc;

    public static String getDescByCode(Integer code) {
        for (RecommendQuestionTypeEnum osEnum : RecommendQuestionTypeEnum.values()) {
            if (osEnum.getCode().equals(code)) {
                return osEnum.desc;
            }
        }
        return "";
    }

    public static Integer getCodeByDesc(String desc) {
        for (RecommendQuestionTypeEnum osEnum : RecommendQuestionTypeEnum.values()) {
            if (osEnum.getDesc().equals(desc)) {
                return osEnum.code;
            }
        }
        return null;
    }
    public static RecommendQuestionTypeEnum getByCode(String code) {
        for (RecommendQuestionTypeEnum osEnum : RecommendQuestionTypeEnum.values()) {
            if (osEnum.getCode().equals(code)) {
                return osEnum;
            }
        }
        return null;
    }
}
