package com.grgbanking.wangdao.domain.param.write.ai;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("写作 - 摘要生成 - 页面响应")
public class WriteSummaryWebResp {

    @ApiModelProperty("文档ID")
    private Long docId;

    @ApiModelProperty("AI-响应")
    private String content;
}
