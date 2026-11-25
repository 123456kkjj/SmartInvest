package com.grgbanking.wangdao.domain.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.grgbanking.wangdao.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@ApiModel("图片")
@TableName("write_image")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class WriteImage extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty("id")
    private Long id;

    @TableField("library_id")
    @ApiModelProperty("所属图库id")
    private Long libraryId;

    @TableField("image_name")
    @ApiModelProperty("图片名称")
    private String imageName;

    @TableField("file_id")
    @ApiModelProperty("文件id")
    private Long fileId;

    @TableField("url")
    @ApiModelProperty("图片url")
    private String url;

    @TableField("image_size")
    @ApiModelProperty("图片大小(字节)")
    private Long imageSize;
}