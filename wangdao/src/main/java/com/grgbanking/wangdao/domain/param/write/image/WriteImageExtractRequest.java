package com.grgbanking.wangdao.domain.param.write.image;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;

@Data
@ApiModel(value = "文档抽图请求")
public class WriteImageExtractRequest {

    @NotNull(message = "图库id不能为空")
    @ApiModelProperty(value = "图库id", required = true)
    private Long libraryId;

    @ApiModelProperty(value = "Word文档(.docx/.doc，大小不超过50MB)", required = true)
    private MultipartFile file;
}