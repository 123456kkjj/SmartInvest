package com.grgbanking.wangdao.domain.model;

import com.grgbanking.wangdao.base.entity.BaseEntity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.experimental.Accessors;
import java.io.Serializable;
import lombok.Data;

/**
 * 聊天模型信息表
 * @TableName chat_bot
 */
@Data
@Accessors(chain = true)
@TableName("chat_bot")
@ApiModel("聊天模型")
public class ChatBot extends BaseEntity implements Serializable {

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty("id")
    private Long id;

    /**
     * 模型类型
     */
    @ApiModelProperty("模型类型")
    private Integer modelType;

    /**
     * 模型名称
     */
    @ApiModelProperty("模型名称")
    private String modelName;

    /**
     * 模型编码
     */
    @ApiModelProperty("模型编码")
    private String modelCode;

    /**
     * 模型描述
     */
    @ApiModelProperty("模型描述")
    private String modelDesc;

    /**
     * 欢迎语
     */
    @ApiModelProperty("欢迎语")
    private String welcome;

    /**
     * 是否默认模型
     */
    @ApiModelProperty("是否默认模型")
    private boolean defaultKey;

    /**
     * 是否展示 0否 1是
     */
    @ApiModelProperty("是否展示 0否 1是")
    private boolean showKey;

    /**
     * 排序号
     */
    @ApiModelProperty("排序号")
    private Integer orderNum;

    /**
     * 问题请求地址
     */
    @ApiModelProperty("问题请求地址")
    private String questionUrl;

    /**
     * 是否支持深度思考
     */
    @ApiModelProperty("是否支持深度思考")
    private boolean deepThinkFlag;

    /**
     * 深度思考地址
     */
    @ApiModelProperty("深度思考地址")
    private String deepThinkUrl;

    /**
     * 是否支持联网搜索
     */
    @ApiModelProperty("是否支持联网搜索")
    private boolean webSearchFlag;

    /**
     * 是否支持文件解析
     */
    @ApiModelProperty("是否支持文件解析")
    private boolean fileTransferFlag;

    /**
     * 网页图标
     */
    @ApiModelProperty("网页图标")
    private String showIcon;

    /**
     * 推流方式 0-不推流，1-增量 2-全量
     */
    @ApiModelProperty("推流方式 0-不推流，1-增量 2-全量")
    private Integer streamType;

    /**
     * 联想标识 0-关闭 1-开启
     */
    @ApiModelProperty("联想标识 0-关闭 1-开启")
    private boolean thinkFlag;

    /**
     * 联想开始符
     */
    @ApiModelProperty("联想开始符")
    private String thinkHead;

    /**
     * 联想结束符
     */
    @ApiModelProperty("联想结束符")
    private String thinkTail;

    /**
     * 是否进行文本风险检测
     */
    @ApiModelProperty("是否进行文本风险检测")
    private boolean textCheckFlag;

    /**
     * 备注
     */
    @ApiModelProperty("备注")
    private String remark;

}
