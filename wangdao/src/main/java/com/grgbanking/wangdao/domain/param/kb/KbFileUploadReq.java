package com.grgbanking.wangdao.domain.param.kb;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author wuzefan
 * @date 2026-09-08
 */
@Data
@ApiModel(value = "KbFileUploadReq", description = "知识库上传参数")
public class KbFileUploadReq {

    @ApiModelProperty(value = "目标文件夹id,顶级父ID为-1")
    private Long folderId;

    @ApiModelProperty(value = "上传文件夹时的文件夹名称（上传文件时不传）")
    private String folderName;

    @ApiModelProperty(value = "文件数组（上传文件夹时文件名为相对路径）", required = true)
    private MultipartFile[] files;
}