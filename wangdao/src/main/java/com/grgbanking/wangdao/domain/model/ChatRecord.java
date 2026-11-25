package com.grgbanking.wangdao.domain.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.grgbanking.wangdao.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 问答记录表
 *
 * @TableName chat_record
 */
@ApiModel("问答历史记录")
@TableName("chat_record")
@Data
public class ChatRecord extends BaseEntity implements Serializable {

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty("id")
    private Long id;
    /**
     * 应用主键（助手/模型）
     */
    @ApiModelProperty("应用主键（助手/模型）")
    private Long modelId;

    /**
     * 记录类型
     */
    @ApiModelProperty("记录类型 0-助手 1-模型")
    private Integer type;

    /**
     * 用户主键
     */
    @ApiModelProperty("用户主键")
    private Long userId;
    /**
     * 问答流水号
     */
    @ApiModelProperty("问答流水号")
    private String chatNo;
    /**
     * 问题
     */
    @ApiModelProperty("问题")
    private String question;
    /**
     * 回答
     */
    @ApiModelProperty("回答")
    private String answer;

    /**
     * 是否第一个问题
     */
    @ApiModelProperty("是否第一个问题")
    private Boolean first;

    /**
     * 是否展示，0否，1是 默认1
     */
    @TableField(value ="`show`")
    @ApiModelProperty("是否展示，1是，0否")
    private Boolean show;

    /**
     * 回答次数，默认1
     */
    @ApiModelProperty("回答次数，默认1")
    private Long answerCount;

    /**
     * 反馈结果：true点赞，false点踩
     */
    @ApiModelProperty("反馈结果：true点赞，false点踩")
    private Boolean feedbackResult;
    /**
     * 反馈内容，点踩时使用
     */
    @ApiModelProperty("反馈内容，点踩时使用")
    private String feedbackContent;

    /**
     * 是否深度搜索
     */
    @ApiModelProperty("是否深度搜索")
    private boolean deepSearchFlag;

    /**
     * 是否网络搜索
     */
    @ApiModelProperty("是否网络搜索")
    private boolean webSearchFlag;

    /**
     * 网络搜索结果
     */
    @ApiModelProperty("网络搜索结果")
    private String webContent;

    /**
     * 是否文件上传
     */
    @ApiModelProperty("是否文件上传")
    private boolean fileUploadFlag;

    /**
     * 文件内容
     */
    @ApiModelProperty("文件内容")
    private String fileContent;

    /**
     * 文件信息
     */
    @ApiModelProperty("文件信息")
    private String fileInfo;

    /**
     * promptContent
     */
    @ApiModelProperty("prompt内容")
    private String promptContent;

    /**
     * 备注
     */
    @ApiModelProperty("备注")
    private String remark;

}
