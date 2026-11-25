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
public enum YesOrNoEnum {


    YES  (1, "是"),
    NO   (0, "否");

    private Integer code;

    private String desc;

    public static String getDescByCode(Integer code) {
        for (YesOrNoEnum osEnum : YesOrNoEnum.values()) {
            if (osEnum.getCode().equals(code)) {
                return osEnum.desc;
            }
        }
        return "";
    }

    public static Integer getCodeByDesc(String desc) {
        for (YesOrNoEnum osEnum : YesOrNoEnum.values()) {
            if (osEnum.getDesc().equals(desc)) {
                return osEnum.code;
            }
        }
        return null;
    }
    public static YesOrNoEnum getByCode(String code) {
        for (YesOrNoEnum osEnum : YesOrNoEnum.values()) {
            if (osEnum.getCode().equals(code)) {
                return osEnum;
            }
        }
        return null;
    }
}
