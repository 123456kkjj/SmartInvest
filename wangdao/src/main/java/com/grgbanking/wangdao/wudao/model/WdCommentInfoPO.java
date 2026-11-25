package com.grgbanking.wangdao.wudao.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 悟道问答评论信息
 * @TableName wd_comment_info
 */
@TableName(value ="wd_comment_info")
@Data
public class WdCommentInfoPO implements Serializable {
    /**
     * id
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;


    /**
     * 评分（0-5）
     */
    @TableField(value = "score")
    private Integer score;

    /**
     * 标签（1-答非所问， 2没有帮助 3-不够全面 4-逻辑问题）
     */
    @TableField(value = "label")
    private Integer label;

    /**
     * 反馈
     */
    @TableField(value = "feedback")
    private String feedback;

    /**
     * 消息id
     */
    @TableField(value = "message_id")
    private String messageId;

    /**
     * 用户id
     */
    @TableField(value = "user_id")
    private String userId;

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

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}