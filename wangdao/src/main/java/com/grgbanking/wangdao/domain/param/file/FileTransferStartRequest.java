package com.grgbanking.wangdao.domain.param.file;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Accessors(chain = true)
@ApiModel(value = "FileTransferStartRequest", description = "文件识别开始请求")
public class FileTransferStartRequest {

    @NotBlank(message = "[任务标识]不能为空")
    @ApiModelProperty(value = "任务标识，前端生成，每个文件唯一")
    private String taskId;

    @NotNull(message = "[文件]不能为空")
    @ApiModelProperty(value = "文件")
    private MultipartFile file;
}
