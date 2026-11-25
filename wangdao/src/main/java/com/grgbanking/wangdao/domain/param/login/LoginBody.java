package com.grgbanking.wangdao.domain.param.login;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;

/**
 * 用户登录对象
 * 
 * @author ryan
 */
@ApiModel("用户登录入参模型")
@Data
public class LoginBody {
    /**
     * 用户名
     */
    @ApiModelProperty(value = "用户名",required = true)
    @NotEmpty(message = "用户名不能为空")
    private String username;

    /**
     * 用户密码
     */
    @ApiModelProperty(value = "用户密码",required = true)
    @NotEmpty(message = "用户密码不能为空")
    private String password;

    /**
     *
     */
    @ApiModelProperty(value = "验证key",required = true)
    @NotEmpty(message = "key不能为空")
    private String key;

    /**
     * 验证码
     */
    @ApiModelProperty(value = "验证码",required = true)
    @NotEmpty(message = "验证码不能为空")
    private String captcha;

    @ApiModelProperty(value = "验证方式 0-验证码 1-滑动码")
    private int type;
}
