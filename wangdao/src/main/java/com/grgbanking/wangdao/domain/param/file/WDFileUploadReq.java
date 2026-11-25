package com.grgbanking.wangdao.domain.param.file;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;

/**
 * @author futikang
 * @version 1.0
 * @date 2025-06-04
 * @description
 */
@Data
public class WDFileUploadReq {

    @ApiModelProperty(value = "配置ID", required = true)
    @NotNull(message = "配置id不能为空")
    private Long configId;

    @NotNull(message = "[文件]不能为空")
    @ApiModelProperty(value = "文件")
    private MultipartFile file;

}
