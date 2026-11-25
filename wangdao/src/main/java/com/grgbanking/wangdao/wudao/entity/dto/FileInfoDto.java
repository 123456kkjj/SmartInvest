package com.grgbanking.wangdao.wudao.entity.dto;

import cn.hutool.core.annotation.Alias;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @company 广州广电运通智能科技有限公司
 * @ClassName FileInfoDto
 * @Description
 * @Author xiaoma
 * @Date 2025/5/26 11:12
 * @Version 1.0
 */

@Data
public class FileInfoDto {

    @ApiModelProperty(value = "文件id", required = true)
    @Alias("file_id")
    private Long fileId;

    @ApiModelProperty(value = "文件名称", required = true)
    @Alias("file_name")
    private String fileName; // 用户id

    @ApiModelProperty(value = "文件路径", required = true)
    @Alias("file_url")
    private String fileUrl;
}
