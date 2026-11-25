package com.grgbanking.wangdao.domain.param.write.template;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
@ApiModel("写作 - 基于模板写作 - 前端请求")
public class WriteTemplateWatchWebReq {

    @NotNull(message = "文章标题")
    @ApiModelProperty(value = "文章标题", required = true)
    private String title;

    @NotNull(message = "全文生成的结果")
    @ApiModelProperty(value = "全文生成的结果", required = true)
    private String content;

    @NotNull(message = "模板ID不能为空")
    @ApiModelProperty(value = "模板ID", required = true)
    private Long templateId;

}
