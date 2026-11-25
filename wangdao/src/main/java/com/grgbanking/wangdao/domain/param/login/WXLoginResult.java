package com.grgbanking.wangdao.domain.param.login;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.grgbanking.wangdao.domain.model.ApplyUser;
import com.grgbanking.wangdao.domain.model.SysUser;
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
@ApiModel("微信登录结果")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WXLoginResult {
    @ApiModelProperty("登录状态 0-未申请，1-审核中，2-审核通过，3-审核不通过")
    private Integer status;
    @ApiModelProperty("微信用户标识")
    private String openid;
    @ApiModelProperty("登录用户标识（审核通过才会有登录token")
    private String token;
    @ApiModelProperty("消息（审核不通过时会有值")
    private String msg;

    @ApiModelProperty("上一次申请信息")
    private ApplyUser applyInfo;

    @ApiModelProperty("用户信息（生活通过才会有")
    private SysUser sysUser;
}
