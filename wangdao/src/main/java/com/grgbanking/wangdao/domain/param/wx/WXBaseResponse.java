package com.grgbanking.wangdao.domain.param.wx;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description TODO
 * @Author ranyao
 * @Date 2023-08-28 15:54
 */
@Data
public class WXBaseResponse {
    private Integer errcode;

    private String errmsg;
}
