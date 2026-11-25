package com.grgbanking.wangdao.domain.param.login;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;

/**
 * 平台登录对象
 * 
 * @author ryan
 */
@ApiModel("COP平台登录结果")
@Data
public class COPLoginResult {

    @ApiModelProperty(value = "cop用户加密信息",required = true)
    private String token;

    @ApiModelProperty(value = "过期时间",required = true)
    private Long expireTime;
}
