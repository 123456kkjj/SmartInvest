package com.grgbanking.wangdao.domain.param.app;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("悟道配置基础信息")
public class WDConfigSimpleVO {

    @ApiModelProperty("ID")
    private Long id;

    @ApiModelProperty("应用名称")
    private String appName;

    @ApiModelProperty("应用描述")
    private String appDesc;

    @ApiModelProperty("是否默认模型")
    private boolean defaultKey;

    @ApiModelProperty("是否展示 0否 1是")
    private boolean showKey;

    @ApiModelProperty("展示图标")
    private String showIcon;

    @ApiModelProperty("序号")
    private Integer orderNum;

}
