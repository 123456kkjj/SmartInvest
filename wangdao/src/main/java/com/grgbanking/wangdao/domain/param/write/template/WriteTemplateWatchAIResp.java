package com.grgbanking.wangdao.domain.param.write.template;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel("写作 - 基于模板写作 - 算法响应")
public class WriteTemplateWatchAIResp {

    @ApiModelProperty(value = "响应码", required = true)
    private Integer code;

    @ApiModelProperty(value = "响应消息", required = true)
    private String messages;

    @ApiModelProperty(value = "匹配素材模板的结果", required = true)
    private List<WriteTemplateWatchAIData> data;
}
