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
@ApiModel("COP平台登录入参模型")
@Data
public class COPLoginBody {

    @ApiModelProperty(value = "cop用户加密信息",required = true)
    @NotEmpty(message = "token不能为空")
    private String token;

    @ApiModelProperty(value = "要访问的模型编码")
    private String modelCode;
}
