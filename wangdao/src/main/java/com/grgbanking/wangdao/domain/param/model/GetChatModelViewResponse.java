package com.grgbanking.wangdao.domain.param.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;
import java.util.Map;

/**
* 模型信息表
* @TableName chat_model
*/
@Data
@Accessors(chain = true)
@TableName("chat_model")
@ApiModel("问答应用")
public class GetChatModelViewResponse {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("模型类型 1-AI助手 2-通用大模型 3-银行智能客服 4-国资AI助手")
    private Integer modelType;

    @ApiModelProperty("模型名称")
    private String modelName;

    @ApiModelProperty("模型编码")
    private String modelCode;

    @ApiModelProperty("模型描述")
    private String modelDesc;

    @ApiModelProperty("欢迎语")
    private String welcome;

    @ApiModelProperty("默认项 （只存在一个）")
    private Boolean defaultKey;

    @ApiModelProperty("电脑端是否展示")
    private Boolean showKey;

    @ApiModelProperty("微信端是否展示")
    private Boolean showWechat;

    @ApiModelProperty("排序")
    private Integer orderNum;

    @ApiModelProperty("访问方式 1-提问 2-跳转")
    private Integer useType;

    @ApiModelProperty("评价形式 0无评价,1点赞点踩评价,2星级评价 默认0")
    private Integer evaluateType;

    @ApiModelProperty("模型跳转地址")
    private String modelUrl;

    @ApiModelProperty("web端图标")
    private String webIcon;

    @ApiModelProperty("微信端图标")
    private String wechatIcon;

    @ApiModelProperty("推流方式 0-不推流，1-增量 2-全量")
    private Integer streamType;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("是否选中")
    private boolean selectKey;

    @ApiModelProperty("常见问题列表")
    private List<String> faqList;

    @TableField(exist = false)
    @ApiModelProperty("常见问题集合")
    private Map<String, String> faqMap;
}
