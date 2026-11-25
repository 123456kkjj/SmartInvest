package com.grgbanking.wangdao.domain.param.write.ai;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel("写作 - 关键词生成 - 算法响应")
public class WriteKeywordsGenerateAIResp {

    @ApiModelProperty(value = "模型生成的关键词", required = true)
    private List<String> response;
}
