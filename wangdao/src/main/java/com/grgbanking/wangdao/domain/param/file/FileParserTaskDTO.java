package com.grgbanking.wangdao.domain.param.file;

import com.grgbanking.wangdao.base.constant.FileParserTaskTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Accessors(chain = true)
@ApiModel(value = "FileParserTaskDTO", description = "文件解析任务数据")
public class FileParserTaskDTO {

    @ApiModelProperty(value = "任务ID")
    private String taskId;

    @ApiModelProperty(value = "任务类型")
    private FileParserTaskTypeEnum taskType;
}
