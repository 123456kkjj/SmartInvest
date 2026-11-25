package com.grgbanking.wangdao.domain.param.file;

import com.grgbanking.wangdao.base.constant.Constants;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

@NoArgsConstructor
@Data
@Accessors(chain = true)
@ApiModel(value = "FileUploadResult", description = "文件上传结果")
public class FileUploadResult implements Serializable {

    private static final long serialVersionUID = 8468859807293163752L;

    public FileUploadResult(Long id, String s3BucketName, String s3Key) {
        this.id = id;
        this.s3BucketName = s3BucketName;
        this.s3Key = s3Key;
        this.fileUrl = Constants.MINIO_URL_PREFIX.concat("/").concat(s3BucketName).concat("/").concat(s3Key);
    }

    public FileUploadResult(Long id, String s3BucketName, String s3Key, String endpoint) {
        this.id = id;
        this.s3BucketName = s3BucketName;
        this.s3Key = s3Key;
        this.fileUrl = Constants.MINIO_URL_PREFIX.concat("/").concat(s3BucketName).concat("/").concat(s3Key);
        this.fullUrl = endpoint.concat("/").concat(s3BucketName).concat("/").concat(s3Key);
    }

    @ApiModelProperty(value = "文件主键")
    private Long id;

    @ApiModelProperty(value = "S3 桶名称")
    private String s3BucketName;

    @ApiModelProperty(value = "S3 文件 Key")
    private String s3Key;

    @ApiModelProperty(value = "文件URL")
    private String fileUrl;

    @ApiModelProperty(value = "文件完整地址")
    private String fullUrl;
}
