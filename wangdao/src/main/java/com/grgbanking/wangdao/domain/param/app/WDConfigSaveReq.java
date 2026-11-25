package com.grgbanking.wangdao.domain.param.app;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
@ApiModel("悟道配置保存参数")
public class WDConfigSaveReq {

    @ApiModelProperty("应用名称")
    @NotBlank(message = "应用名称不允许为空")
    private String appName;

    @ApiModelProperty("应用描述")
    private String appDesc;

    @ApiModelProperty("欢迎语")
    private String welcome;

    @ApiModelProperty("appid")
    @NotBlank(message = "应用ID不允许为空")
    private String appid;

    @ApiModelProperty("accessKey")
    @NotBlank(message = "accessKey不允许为空")
    private String accessKey;

    @ApiModelProperty("secretKey")
    @NotBlank(message = "secretKey不允许为空")
    private String secretKey;

    @ApiModelProperty("服务地址")
    @NotBlank(message = "服务地址不允许为空")
    private String serverUrl;

    @ApiModelProperty("是否默认模型")
    private boolean defaultKey;

    @ApiModelProperty("是否展示 false否 true是")
    private boolean showKey;

    @ApiModelProperty("展示图标")
    private String showIcon;

    @ApiModelProperty("序号")
    private Integer orderNum;

    @ApiModelProperty("是否支持深度思考")
    private boolean deepThinkFlag;

    @ApiModelProperty("是否支持文件上传（false-否 true-是）")
    private boolean uploadFileFlag;

    @ApiModelProperty("是否支持联网搜索（false-否 true-是）")
    private boolean webSearchFlag;

    @ApiModelProperty("联网搜索地址")
    private String webSearchUrl;

    @ApiModelProperty("是否支持问题联想（0-否 1-是）")
    private boolean questionAssociateFlag;

    @ApiModelProperty("问题联想服务地址")
    private String questionAssociateUrl;

    @ApiModelProperty("是否启用推荐问题")
    private boolean recommendQuestionFlag;

    @ApiModelProperty("推荐问题类型【0-无配置1-悟道2-本地3-远程】")
    private Integer recommendQuestionType;

    @ApiModelProperty("远程推荐问题地址")
    private String recommendQuestionUrl;

}
