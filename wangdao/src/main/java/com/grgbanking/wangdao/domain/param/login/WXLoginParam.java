package com.grgbanking.wangdao.domain.param.login;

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
@ApiModel("微信登录参数")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WXLoginParam {
    @ApiModelProperty("微信code")
    private String code;
}
