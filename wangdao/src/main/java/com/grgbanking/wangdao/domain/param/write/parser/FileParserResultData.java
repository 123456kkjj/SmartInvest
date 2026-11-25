package com.grgbanking.wangdao.domain.param.write.parser;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("写作 - 文件解析结果 - 响应")
public class FileParserResultData {

    @ApiModelProperty("文件ID(可能为空)")
    private Long id;

    @ApiModelProperty("文件名(可能为空)")
    private String name;

    @ApiModelProperty("内容")
    private String content;
}
