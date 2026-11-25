package com.grgbanking.wangdao.domain.param.config;

import com.grgbanking.wangdao.base.annotation.EnumValue;
import com.grgbanking.wangdao.base.constant.SysConfigTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
@ApiModel("系统配置入参对象")
public class SysConfigSaveRequest {

    @Size(max = 100,message = "配置编码长度不能超过32")
    @NotBlank(message = "配置编码不能为空")
    @ApiModelProperty(value = "配置编码")
    private String paramCode;

    @Size(max = 2000,message = "配置值长度不能超过2000")
    @NotBlank(message = "参数编码不能为空")
    @ApiModelProperty(value = "配置值")
    private String paramValue;

    @EnumValue(enumClass = SysConfigTypeEnum.class, keyColumn = "code")
    @ApiModelProperty(value = "配置类型【0系统参数1非系统参数】")
    private Integer paramType;

    @ApiModelProperty(value = "状态【0正常，1异常】")
    private Integer status;

    @Size(max = 255,message = "备注长度不能超过255")
    @ApiModelProperty(value = "备注信息")
    private String remark;
}
