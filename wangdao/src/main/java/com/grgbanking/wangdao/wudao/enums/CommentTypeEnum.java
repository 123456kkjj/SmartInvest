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
public enum CommentTypeEnum {


    //类型（1-点赞 2-点踩）
    LIKE      (1, "点赞"),
    DISLIKE   (2, "点踩");

    private Integer code;

    private String desc;

    public static String getDescByCode(Integer code) {
        for (CommentTypeEnum osEnum : CommentTypeEnum.values()) {
            if (osEnum.getCode().equals(code)) {
                return osEnum.desc;
            }
        }
        return "";
    }

    public static Integer getCodeByDesc(String desc) {
        for (CommentTypeEnum osEnum : CommentTypeEnum.values()) {
            if (osEnum.getDesc().equals(desc)) {
                return osEnum.code;
            }
        }
        return null;
    }
    public static CommentTypeEnum getByCode(String code) {
        for (CommentTypeEnum osEnum : CommentTypeEnum.values()) {
            if (osEnum.getCode().equals(code)) {
                return osEnum;
            }
        }
        return null;
    }
}
