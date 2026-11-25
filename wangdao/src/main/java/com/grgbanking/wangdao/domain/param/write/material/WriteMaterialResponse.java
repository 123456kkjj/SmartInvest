package com.grgbanking.wangdao.domain.param.write.material;

import java.time.LocalDateTime;


import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
*  VO
*
* @author lin
* @date 2025-06-12
*/
@Data
@ApiModel(value = "素材库VO", description = "素材库VO")
public class WriteMaterialResponse {
    private static final long serialVersionUID = 1L;

    private Long id;

    /**
     * 上级id(-1为根目录)
     */

    @ApiModelProperty(value = "上级id(-1为根目录)", name = "parentId")
    private Long parentId;


    /**
     * 文件名称
     */
    @ApiModelProperty(value = "文件名称", name = "fileName")
    private String fileName;

    /**
     * 文件id
     */
    @ApiModelProperty(value = "文件id", name = "fileId")
    private Long fileId;

    /**
     * 素材类型（1:文件夹,2:文件）
     */
    @ApiModelProperty(value = "素材类型（1:文件夹,2:文件）", name = "materialType")
    private Integer materialType;

    /**
     * 状态(1:解析中、2:失败 3:已完成)
     */
    @ApiModelProperty(value = "状态(1:解析中、2:失败 3:已完成)", name = "materialStatus")
    private Integer materialStatus;

    /**
     * 文件大小
     */
    @ApiModelProperty(value = "文件大小", name = "materialSize")
    private Long materialSize;

    /**
     * 文件内容
     */
    @ApiModelProperty(value = "文件内容", name = "materialContent")
    private String materialContent;


    /**
     * 标签名称
     */
    @ApiModelProperty(value = "标签名称", name = "labelName")
    private String labelName;

    /**
     * 路径url
     */
    @ApiModelProperty(value = "路径url", name = "url")
    private String url;


    /**
     * 创建人主键
     */
    @ApiModelProperty(value = "创建人主键", name = "createId")
    private Long createId;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ApiModelProperty(value = "创建时间", name = "createTime")
    private LocalDateTime createTime;

    @ApiModelProperty(value = "创建人", name = "username")
    private String username;

    @ApiModelProperty(value = "备注", name = "remark")
    private String remark;

    @ApiModelProperty(value = "总文件数量")
    private Integer totalFileCount;

    @ApiModelProperty(value = "成功文件数量")
    private Integer successFileCount;
}