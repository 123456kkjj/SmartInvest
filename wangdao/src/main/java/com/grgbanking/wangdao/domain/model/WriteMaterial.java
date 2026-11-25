package com.grgbanking.wangdao.domain.model;

import java.util.Date;
import java.io.Serializable;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import com.grgbanking.wangdao.base.entity.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
*  Entity
*
* @author lin
* @date 2025-06-12
*/
@TableName("write_material")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class WriteMaterial extends BaseEntity implements Serializable {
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
     * 文件名称
     */
    @TableField(value = "file_name")
    private String fileName;

    /**
     * 文件id
     */
    @TableField(value = "file_id")
    private Long fileId;

    /**
     * 素材类型（1:文件夹,2:文件）
     */
    @TableField(value = "material_type")
    private Integer materialType;

    /**
     * 状态(1:解析中、2:失败 3:已完成)
     */
    @TableField(value = "material_status")
    private Integer materialStatus;

    /**
     * 路径
     */
    @TableField(value = "path")
    private String path;
    /**
     * 各级父文件夹ID以及当前文件夹id（以逗号隔开）
     */
    @TableField(value = "parent_folder_ids")
    private String parentFolderIds;


    /**
     * 路径url
     */
    @TableField(value = "url")
    private String url;

    /**
     * 文件大小
     */
    @TableField(value = "material_size")
    private Long materialSize;

    /**
     * 文件内容
     */
    @TableField(value = "material_content")
    private String  materialContent;
    /**
     * 备注
     */
    @TableField(value = "remark")
    private String remark;

    /**
     * 标签
     */
    @TableField(value = "label_name")
    private String labelName;

    @TableField(exist = false)
    private String username;




}