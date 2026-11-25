package com.grgbanking.wangdao.domain.param.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@TableName("chat_bot")
@ApiModel("问答模型视图响应")
public class GetChatBotViewResponse {

    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("模型类型")
    private Integer modelType;

    @ApiModelProperty("模型名称")
    private String modelName;

    @ApiModelProperty("模型编码")
    private String modelCode;

    @ApiModelProperty("模型描述")
    private String modelDesc;

    @ApiModelProperty("欢迎语")
    private String welcome;

    @ApiModelProperty("是否默认模型")
    private Boolean defaultKey;

    @ApiModelProperty("是否展示 0否 1是")
    private Boolean showKey;

    @ApiModelProperty("排序号")
    private Integer orderNum;

    @ApiModelProperty("是否支持深度思考")
    private Boolean deepThinkFlag;

    @ApiModelProperty("深度思考地址")
    private String deepThinkUrl;

    @ApiModelProperty("是否支持联网搜索")
    private Boolean webSearchFlag;

    @ApiModelProperty("联网搜索地址")
    private String webSearchUrl;

    @ApiModelProperty("是否支持文件解析")
    private Boolean fileTransferFlag;

    @ApiModelProperty("文件解析地址")
    private String fileTransferUrl;

    @ApiModelProperty("是否检查tokenize")
    private Boolean tokenizeCheckFlag;

    @ApiModelProperty("tokenize校验地址")
    private String tokenizeCheckUrl;

    @ApiModelProperty("tokenize上限")
    private Integer tokenizeCheckLimit;

    @ApiModelProperty("网页图标")
    private String showIcon;

    @ApiModelProperty("推流方式 0-不推流，1-增量 2-全量")
    private Integer streamType;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("是否选中")
    private boolean selectKey;
}
