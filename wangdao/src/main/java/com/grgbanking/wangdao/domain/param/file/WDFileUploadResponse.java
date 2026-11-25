package com.grgbanking.wangdao.domain.param.file;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author futikang
 * @version 1.0
 * @date 2025-06-04
 * @description 悟道上传文件响应数据
 */
@Data
@ApiModel("悟道文件上传响应参数")
public class WDFileUploadResponse {

    @ApiModelProperty(value = "文件ID",example = "1")
    private Long fileId;

    @ApiModelProperty(value = "文件名称",example = "fileName.doc")
    private String fileName;

    @ApiModelProperty(value = "文件URL",example = "https://baidu.com/file.txt")
    private String fileUrl;

    @ApiModelProperty(value = "文件大小", example = "2048")
    private Long fileSize;

    @ApiModelProperty(value = "文件创建时间", example = "2025-06-04T14:43:47")
    private LocalDateTime createAt;

    @ApiModelProperty(value = "文件更新时间", example = "2025-06-04T14:43:47")
    private LocalDateTime  updateAt;
}
