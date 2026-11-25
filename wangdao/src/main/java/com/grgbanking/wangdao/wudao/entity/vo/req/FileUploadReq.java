package com.grgbanking.wangdao.wudao.entity.vo.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @company 广州广电运通智能科技有限公司
 * @ClassName ChatListReq
 * @Description
 * @Author xiaoma
 * @Date 2025/4/30 15:37
 * @Version 1.0
 */

@Data
@ApiModel("文件上传请求参数")
public class FileUploadReq {

    @ApiModelProperty(value = "应用ID")
    private String appid;

    @ApiModelProperty(value = "文件", required = true)
    @NotNull(message = "文件不能为空")
    private MultipartFile file;
}
