package com.grgbanking.wangdao.wudao.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 悟道本地配置推荐问信息表
 * @TableName wd_local_question_info
 */
@TableName(value ="wd_local_question_info")
@Data
public class WdLocalQuestionInfoPO implements Serializable {
    /**
     * 
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * APPID
     */
    @TableField(value = "appid")
    private String appid;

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

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}