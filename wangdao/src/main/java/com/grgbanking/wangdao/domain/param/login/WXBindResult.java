package com.grgbanking.wangdao.domain.param.login;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.grgbanking.wangdao.domain.model.SysUser;
import com.grgbanking.wangdao.domain.param.wx.WXPhoneInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description TODO
 * @Author ranyao
 * @Date 2023-08-30 8:36
 */
@ApiModel("微信绑定结果")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WXBindResult {
    @ApiModelProperty("绑定状态 0-未绑定 1-已绑定")
    private Integer status;

    @ApiModelProperty("微信用户标识")
    private String openid;

    @ApiModelProperty("登录用户标识（已绑定才会有登录token")
    private String token;

    @ApiModelProperty("手机号（未绑定时才有")
    private String phoneNumber;

    @ApiModelProperty(hidden = true)
    @JsonIgnore
    private SysUser sysUser;
}
