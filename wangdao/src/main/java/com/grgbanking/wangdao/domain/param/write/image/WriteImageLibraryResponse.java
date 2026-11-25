package com.grgbanking.wangdao.domain.param.write.image;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@ApiModel(value = "图片库响应")
public class WriteImageLibraryResponse {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("图库名称")
    private String libraryName;

    @ApiModelProperty("图库描述")
    private String libraryDesc;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;
}