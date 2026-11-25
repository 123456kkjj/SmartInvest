package com.grgbanking.wangdao.domain.param.write.ai;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@ApiModel("写作 - 大纲生成 - 页面请求")
public class WriteOutlineWebReq {

    @NotNull(message="[文档ID]不能为空")
    @ApiModelProperty(value = "文档ID", required = true)
    private Long docId;

    @ApiModelProperty(value = "AI-摘要", required = true)
    private String summary;

}
