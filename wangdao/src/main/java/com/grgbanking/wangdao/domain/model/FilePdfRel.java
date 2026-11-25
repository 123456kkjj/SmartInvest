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

/**
 * @author huangliwen
 * @date 2025/7/18 9:12
 * @description:
 */

@EqualsAndHashCode(callSuper = true)
@TableName("file_pdf_rel")
@Data
@NoArgsConstructor
public class FilePdfRel extends BaseEntity {

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty("id")
    private Long id;


    @TableField(value = "original_file_id")
    private Long originalFileId;


    @TableField(value = "pdf_file_id")
    private Long pdfFileId;



}
