package com.grgbanking.wangdao.domain.param.write.image;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@ApiModel(value = "图片响应")
public class WriteImageResponse {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("所属图库id")
    private Long libraryId;

    @ApiModelProperty("图片名称")
    private String imageName;

    @ApiModelProperty("文件id")
    private Long fileId;

    @ApiModelProperty("图片url")
    private String url;

    @ApiModelProperty("图片大小(字节)")
    private Long imageSize;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;
}