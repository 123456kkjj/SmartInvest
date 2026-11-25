package com.grgbanking.wangdao.wudao.model;

import cn.hutool.core.annotation.Alias;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 文章信息
 * @TableName wd_article_info
 */
@TableName(value ="wd_article_info")
@Data
public class WdArticleInfoPO implements Serializable {
    /**
     * id
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 会话id
     */
    @TableField(value = "conversation_id")
    private String conversationId;

    /**
     * 用户id
     */
    @TableField(value = "user_id")
    private String userId;

    /**
     * 会话标题
     */
    @TableField(value = "content")
    private String content;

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
     * 数据集id
     */
    @TableField(value = "dataset_id")
    @Alias("dataset_id")
    private Integer datasetId;

    /**
     * 数据集名称
     */
    @TableField(value = "dataset_name")
    @Alias("dataset_name")
    private String datasetName;

    /**
     * 文档id
     */
    @TableField(value = "document_id")
    @Alias("document_id")
    private Integer documentId;

    /**
     * 文档名称
     */
    @TableField(value = "document_name")
    @Alias("document_name")
    private String documentName;

    /**
     * 文档链接
     */
    @TableField(value = "document_url")
    @Alias("document_url")
    private String documentUrl;

    /**
     * 高亮下标
     */
    @TableField(value = "duplicate_spans")
    private String duplicateSpans;

    /**
     * 分数
     */
    @TableField(value = "score")
    private Double score;

    /**
     * 分段id
     */
    @TableField(value = "segment_id")
    @Alias("segment_id")
    private String segmentId;

    /**
     * 创建人
     */
    @TableField(value = "created_by")
    @Alias("created_by")
    private String createdBy;

    /**
     * 更新人
     */
    @TableField(value = "updated_by")
    @Alias("updated_by")
    private String updatedBy;

    /**
     * 消息id
     */
    @TableField(value = "message_id")
    private String messageId;


    /**
     * 全文高亮起止坐标
     */
    @TableField(value = "document_location")
    private String documentLocation;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}