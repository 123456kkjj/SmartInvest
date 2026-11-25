package com.grgbanking.wangdao.domain.param.wx;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description TODO
 * @Author ranyao
 * @Date 2023-08-28 15:59
 */
@Data
public class WXTokenResponse extends WXBaseResponse {

    @ApiModelProperty("获取到的凭证")
    private String access_token;

    @ApiModelProperty("凭证有效时间，单位：秒。目前是7200秒之内的值")
    private Integer expires_in;
}
