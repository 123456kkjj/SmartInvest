package com.grgbanking.wangdao.domain.param.kb;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author wuzefan
 * @date 2026-09-08
 */
@Data
@ApiModel(value = "KbFolderCreateReq", description = "新建文件夹参数")
public class KbFolderCreateReq {

    @ApiModelProperty(value = "父文件夹id,顶级父ID为-1")
    private Long parentId;

    @ApiModelProperty(value = "文件夹名称", required = true)
    @NotBlank(message = "文件夹名称不能为空")
    private String folderName;
}