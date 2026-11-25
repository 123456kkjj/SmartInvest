package com.grgbanking.wangdao.domain.param.write.ai;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

@Data
@ApiModel("写作 - 关键词生成 - 算法请求")
public class WriteKeywordsGenerateAIReq {

    @NotBlank(message = "文章标题不能为空")
    @ApiModelProperty(value = "文章标题", required = true)
    private String title;

    @NotBlank(message = "写作场景不能为空")
    @ApiModelProperty(value = "写作场景", required = true)
    private String scene;

    @ApiModelProperty(value = "已输入关键词")
    private List<String> keywordInput;
}
