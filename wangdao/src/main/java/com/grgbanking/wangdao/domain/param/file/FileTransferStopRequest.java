package com.grgbanking.wangdao.domain.param.file;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Accessors(chain = true)
@ApiModel(value = "FileTransferStopRequest", description = "文件识别结束请求")
public class FileTransferStopRequest {

    @NotBlank(message = "[任务标识]不能为空")
    @ApiModelProperty(value = "任务标识，前端生成，每个文件唯一")
    private String taskId;

    @ApiModelProperty(value = "文件ID")
    private Long fileId;
}
