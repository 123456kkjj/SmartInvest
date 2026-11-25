package com.grgbanking.wangdao.domain.param.write.material;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;

/**
 * @author lin
 * @date 2025-06-17
 */
@ApiModel(description = "数据中心 - 上传文件 Request VO")
@Data
public class DataFileUploadReqVO {
    @ApiModelProperty(value = "文件夹名")
    @NotNull(message = "文件夹名不能为空")
    private String folderName;

    @ApiModelProperty(value = "文件夹id" )
    @NotNull(message = "文件夹id不能为空")
    private Long folderId;

    @ApiModelProperty(value = "文件附件")
    @NotNull(message = "文件附件不能为空")
    private MultipartFile[] files;

    @ApiModelProperty(value = "文件附件", example = "audityuanma.png")
    private String path;

}
