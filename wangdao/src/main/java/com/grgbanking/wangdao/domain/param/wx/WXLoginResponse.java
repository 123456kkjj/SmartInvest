package com.grgbanking.wangdao.domain.param.wx;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description TODO
 * @Author ranyao
 * @Date 2023-08-28 15:59
 */
@Data
public class WXLoginResponse extends WXBaseResponse {

    @ApiModelProperty("插件用户的唯一标识")
    private String openid;

    @ApiModelProperty("会话密钥")
    private String session_key;

    @ApiModelProperty("用户在开放平台的唯一标识符")
    private String unionid;
}
