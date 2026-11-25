package com.grgbanking.wangdao.domain.param.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * @Description 模型参数
 * @Author ftk
 * @Date 2025-03-05 9:20
 */
@Data
@ApiModel("模型参数")
public class SaveChatBotRequest {

    @NotNull(message = "[模型类型]不能为空")
    @ApiModelProperty(value = "模型类型", required = true)
    private Integer modelType;

    @NotBlank(message="[模型名称]不能为空")
    @Size(max= 100,message="模型名称长度不能超过100")
    @ApiModelProperty(value = "模型名称", required = true)
    private String modelName;

    @Size(max= 100,message="编码长度不能超过100")
    @ApiModelProperty(value = "模型编码")
    private String modelCode;

    @Size(max= 2000,message="[模型描述]长度不能超过2000")
    @ApiModelProperty("模型描述")
    private String modelDesc;

    @ApiModelProperty("欢迎语")
    private String welcome;

    @ApiModelProperty("是否默认，默认false")
    private boolean defaultKey;

    @ApiModelProperty("是否展示，默认false")
    private boolean showKey;

    @ApiModelProperty("排序号")
    private Integer orderNum;

    @ApiModelProperty("问题请求地址")
    private String questionUrl;

    @ApiModelProperty("是否支持深度思考")
    private boolean deepThinkFlag;

    @ApiModelProperty("深度思考地址")
    private String deepThinkUrl;

    @ApiModelProperty("是否支持联网搜索")
    private boolean webSearchFlag;

    @ApiModelProperty("联网搜索地址")
    private String webSearchUrl;

    @ApiModelProperty("是否支持文件解析")
    private boolean fileTransferFlag;

    @ApiModelProperty("文件解析地址")
    private String fileTransferUrl;

    @ApiModelProperty("是否检查tokenize")
    private boolean tokenizeCheckFlag;

    @ApiModelProperty("tokenize校验地址")
    private String tokenizeCheckUrl;

    @ApiModelProperty("tokenize上限")
    private Integer tokenizeCheckLimit;

    @ApiModelProperty("是否拼装prompt")
    private boolean promptGenerateFlag;

    @ApiModelProperty("prompt拼装地址")
    private String promptGenerateUrl;

    @ApiModelProperty("网页图标")
    private String showIcon;

    @ApiModelProperty("推流方式 0-不推流，1-增量 2-全量")
    private int streamType;

    @ApiModelProperty("联想标识 0-关闭 1-开启")
    private boolean thinkFlag;

    @ApiModelProperty("联想开始符")
    private String thinkHead;

    @ApiModelProperty("联想结束符")
    private String thinkTail;

    @ApiModelProperty("文本风险检测 false-关闭 true-开启")
    private boolean textCheckFlag;

    @Size(max= 255,message="[备注]不能超过255个汉字")
    @ApiModelProperty("备注")
    private String remark;

}
