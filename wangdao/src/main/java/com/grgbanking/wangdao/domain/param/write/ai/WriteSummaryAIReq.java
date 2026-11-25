package com.grgbanking.wangdao.domain.param.write.ai;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

@Data
@ApiModel("写作 - 摘要生成 - 算法请求")
public class WriteSummaryAIReq {

    @NotBlank(message="[标题]不能为空")
    @ApiModelProperty(value = "AI-标题", required = true)
    private String title;

    @ApiModelProperty(value = "文章关键词")
    private List<String> keywords;

    @ApiModelProperty(value = "写作场景")
    private String scene;

    @ApiModelProperty(value = "发文背景")
    private String reason;

    @ApiModelProperty(value = "发文事项")
    private String main_content;

    @ApiModelProperty(value = "其他要求")
    private String remark;

}
