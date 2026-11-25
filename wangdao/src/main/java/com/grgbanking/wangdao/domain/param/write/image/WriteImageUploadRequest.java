package com.grgbanking.wangdao.domain.param.write.image;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;

@Data
@ApiModel(value = "图片上传请求")
public class WriteImageUploadRequest {

    @NotNull(message = "图库id不能为空")
    @ApiModelProperty(value = "图库id", required = true)
    private Long libraryId;

    @ApiModelProperty(value = "图片文件(支持多选，最多5个)")
    private MultipartFile[] files;
}