package com.grgbanking.wangdao.domain.param.file;

import com.grgbanking.wangdao.base.constant.OssType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Data
@Accessors(chain = true)
@ApiModel(value = "GetFileInfoDetailResponse", description = "文件详情查询结果")
public class GetFileInfoDetailResponse implements Serializable {

    private static final long serialVersionUID = 8468859807293163752L;

    @ApiModelProperty(value = "文件主键")
    private Long id;

    @ApiModelProperty(value = "文件原始名称")
    private String originalName;

    @ApiModelProperty(value = "文件名称（去除分隔符和扩展名）")
    private String baseName;

    @ApiModelProperty(value = "拓展名")
    private String extension;

    @ApiModelProperty(value = "内容长度")
    private Long contentLength;

    @ApiModelProperty(value = "内容类型")
    private String contentType;

    @ApiModelProperty(value = "S3 桶名称")
    private String s3BucketName;

    @ApiModelProperty(value = "S3 文件 Key")
    private String s3Key;

    @ApiModelProperty(value = "文件 MD5")
    private String md5;

    @ApiModelProperty(value = "预览 URL")
    private String previewUrl;

    @ApiModelProperty(value = "对象存储类型")
    private OssType ossType;

    @ApiModelProperty(value = "数据附加信息")
    private String dataInfo;

    @ApiModelProperty(value = "文件URL")
    private String fileUrl;
}
