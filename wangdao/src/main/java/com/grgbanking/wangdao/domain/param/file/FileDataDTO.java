package com.grgbanking.wangdao.domain.param.file;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Accessors(chain = true)
@ApiModel(value = "FileDataDTO", description = "文件数据")
public class FileDataDTO {

    @ApiModelProperty(value = "文件主键")
    private Long id;

    @ApiModelProperty(value = "文件名称")
    private String originalName;

    @ApiModelProperty(value = "文件名称（去除分隔符和扩展名）")
    private String baseName;

    @ApiModelProperty(value = "拓展名")
    private String extension;

    @ApiModelProperty(value = "内容长度")
    private Long contentLength;

    @ApiModelProperty(value = "内容类型")
    private String contentType;

    @ApiModelProperty(value = "S3 桶名")
    private String s3BucketName;

    @ApiModelProperty(value = "S3 文件 Key")
    private String s3Key;

    @ApiModelProperty(value = "文件地址")
    private String fileUrl;

    @ApiModelProperty(value = "文件远程地址")
    private String fullUrl;
}
