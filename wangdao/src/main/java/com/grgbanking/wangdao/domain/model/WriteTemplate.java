package com.grgbanking.wangdao.domain.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.grgbanking.wangdao.base.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
*   @author huangliwen
*   @date 2025/6/6 10:52
*   @description: 
*/
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("write_template")
public class WriteTemplate  extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;


    @TableField("file_id")
    private Long fileId;

    @TableField("template_name")
    private String templateName;

    @TableField("preview_pic_url")
    private String previewPicUrl;

    @TableField("template_content")
    private String templateContent;

    @TableField("template_parse_content")
    private String templateParseContent;

}
