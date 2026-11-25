package com.grgbanking.wangdao.domain.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.grgbanking.wangdao.base.entity.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 知识库目录节点 Entity
 *
 * @author wuzefan
 * @date 2026-09-08
 */
@TableName("kb_node")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class KbNode extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty("id")
    private Long id;

    /**
     * 上级id(-1为根目录)
     */
    @TableField(value = "parent_id")
    private Long parentId;

    /**
     * 文件/文件夹名称
     */
    @TableField(value = "node_name")
    private String nodeName;

    /**
     * 节点类型（1:文件夹,2:文件）
     */
    @TableField(value = "node_type")
    private Integer nodeType;

    /**
     * 文件id（sys_file_info主键）
     */
    @TableField(value = "file_id")
    private Long fileId;

    /**
     * 文件大小（字节）
     */
    @TableField(value = "node_size")
    private Long nodeSize;

    /**
     * 全路径
     */
    @TableField(value = "path")
    private String path;

    /**
     * 各级父文件夹ID以及当前id（以逗号隔开）
     */
    @TableField(value = "parent_folder_ids")
    private String parentFolderIds;

    /**
     * Dify知识库ID
     */
    @TableField(value = "dataset_id")
    private String datasetId;

    /**
     * Dify文档ID
     */
    @TableField(value = "dify_doc_id")
    private String difyDocId;

    /**
     * Dify索引批次号
     */
    @TableField(value = "dify_batch")
    private String difyBatch;

    /**
     * 索引状态（0:排队中 1:解析中 2:已完成 3:失败）
     */
    @TableField(value = "index_status")
    private Integer indexStatus;

    /**
     * 已索引分段数
     */
    @TableField(value = "completed_segments")
    private Integer completedSegments;

    /**
     * 分段总数
     */
    @TableField(value = "total_segments")
    private Integer totalSegments;

    /**
     * 失败原因
     */
    @TableField(value = "error_msg")
    private String errorMsg;
}
