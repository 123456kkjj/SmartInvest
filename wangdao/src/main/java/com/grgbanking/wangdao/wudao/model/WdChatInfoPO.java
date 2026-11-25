package com.grgbanking.wangdao.wudao.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 悟道会话详情信息
 * @TableName wd_chat_info
 */
@TableName(value ="wd_chat_info")
@Data
public class WdChatInfoPO implements Serializable {
    /**
     * id
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 用户id
     */
    @TableField(value = "user_id")
    private String userId;

    /**
     * 会话id
     */
    @TableField(value = "conversation_id")
    private String conversationId;

    /**
     * 回答
     */
    @TableField(value = "answer")
    private String answer;

    /**
     * 问题
     */
    @TableField(value = "question")
    private String question;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 消息id
     */
    @TableField(value = "message_id")
    private String messageId;


    /**
     * 类型（1-点赞 2-点踩）
     */
    @TableField(value = "comment_type")
    private Integer commentType;

    /**
     * 深度思考内容
     */
    @TableField(value = "reasoning_content")
    private String reasoningContent;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}