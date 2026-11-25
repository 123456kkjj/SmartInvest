package com.grgbanking.wangdao.domain.param.write.template;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("写作 - 基于模板写作 - 算法响应数据")
public class WriteTemplateWatchAIData {

    @ApiModelProperty(value = "文本", required = true)
    private String text;

    @ApiModelProperty(value = "类型", required = true)
    private String type;

}
