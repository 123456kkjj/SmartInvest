package com.grgbanking.wangdao.domain.param.file;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Accessors(chain = true)
@ApiModel(value = "FileTransferData", description = "文件转换数据")
public class FileTransferData {

    @ApiModelProperty(value = "文件主键")
    private List<FileDataDTO> fileData;

    @ApiModelProperty(value = "文件内容")
    private String fileContent;
}
