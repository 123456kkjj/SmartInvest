package com.grgbanking.wangdao.domain.param.write.image;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
@ApiModel(value = "新增/修改图片库请求")
public class WriteImageLibrarySaveRequest {

    @NotBlank(message = "图库名称不能为空")
    @ApiModelProperty(value = "图库名称", required = true)
    private String libraryName;

    @ApiModelProperty(value = "图库描述")
    private String libraryDesc;
}