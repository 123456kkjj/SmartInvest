package com.grgbanking.wangdao.domain.param.model;

import com.grgbanking.wangdao.base.annotation.EnumValue;
import com.grgbanking.wangdao.base.constant.AssistantTypeConstants;
import com.grgbanking.wangdao.base.constant.ModelTypeConstant;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * @Description 问答模型保存参数
 * @Author ranyao
 * @Date 2023-06-27 8:50
 */
@Data
@ApiModel("问答应用保存参数")
public class SaveChatModelRequest {

    @NotBlank(message="[模型名称]不能为空")
    @Size(max= 100,message="编码长度不能超过100")
    @ApiModelProperty(value = "模型名称", required = true)
    private String modelName;

    @Size(max= 100,message="编码长度不能超过100")
    @ApiModelProperty(value = "模型编码")
    private String modelCode;

    @Size(max= 2000,message="[模型描述]长度不能超过2000")
    @ApiModelProperty("模型描述")
    private String modelDesc;

    @NotNull(message = "[模型类型]不能为空")
    @ApiModelProperty(value = "模型类型 模型类型 1-AI助手 2-通用大模型 3-银行智能客服 4-国资AI助手", required = true)
    @EnumValue(enumClass = ModelTypeConstant.class, keyColumn = "value")
    private Integer modelType;

    @ApiModelProperty(value = "助手分级 1-独立 2-集合 3-子集")
    @EnumValue(enumClass = AssistantTypeConstants.class, keyColumn = "value")
    private Integer assistantType;

    @ApiModelProperty(value = "父助手ID")
    private Integer parentId;

    @ApiModelProperty("是否默认，默认false")
    private boolean defaultKey;

    @ApiModelProperty("电脑端是否展示，默认false")
    private boolean showKey;

    @ApiModelProperty("微信端是否展示，默认false")
    private boolean showWechat;

    @ApiModelProperty("访问方式 1-提问 2-跳转 默认1")
    private Integer useType;

    @ApiModelProperty("评价形式 0无评价,1点赞点踩评价,2星级评价 默认0")
    private Integer evaluateType;

    @ApiModelProperty("模型跳转地址 useType=2时使用")
    private String modelUrl;

    @ApiModelProperty("通用模型地址")
    private String normalModelUrl;

    @ApiModelProperty("api问题接口地址 useType=1时使用")
    private String questionUrl;

    @ApiModelProperty("api问题-gi求数据接口地址 useType=1时使用")
    private String questionDataUrl;

    @ApiModelProperty("api关键词请求地址 useType=1，modelType=1、3、4时使用")
    private String keywordUrl;

    @ApiModelProperty("关键词查找领域 useType=1，modelType=1、3、4时使用")
    private String keywordDomain;

    @ApiModelProperty("欢迎语")
    private String welcome;

    @ApiModelProperty("web端图标")
    private String webIcon;

    @ApiModelProperty("微信端图标")
    private String wechatIcon;

    @ApiModelProperty("推流方式 0-不推流，1-增量 2-全量")
    private int streamType;

    @ApiModelProperty("联想标识 0-关闭 1-开启")
    private int thinkFlag;

    @ApiModelProperty("联想开始符")
    private String thinkHead;

    @ApiModelProperty("联想结束符")
    private String thinkTail;

    @ApiModelProperty("是否有开屏按钮，默认false")
    private boolean startButton;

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

    @ApiModelProperty("是否开启文本风险检测")
    private boolean textCheckFlag;

    @ApiModelProperty("序号")
    private Integer orderNum;
}
