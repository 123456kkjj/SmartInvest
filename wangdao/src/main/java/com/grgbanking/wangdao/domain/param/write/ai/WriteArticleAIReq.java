package com.grgbanking.wangdao.domain.param.write.ai;

import com.alibaba.fastjson2.JSONArray;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@ApiModel("写作 - 文章生成 - 算法请求")
public class WriteArticleAIReq {

    @NotBlank(message="[文章标题]不能为空")
    @ApiModelProperty(value = "文章标题", required = true)
    private String title;

    @NotNull(message="[文章大纲]不能为空")
    @ApiModelProperty(value = "文章大纲", required = true)
    private JSONArray outline;

    @ApiModelProperty(value = "关键词")
    private List<String> keywords;

    @ApiModelProperty(value = "写作场景")
    private String scene;

    @ApiModelProperty(value = "文章摘要")
    private String summary;

    @ApiModelProperty(value = "发文背景")
    private String reason;

    @ApiModelProperty(value = "发文事项")
    private String main_content;

    @ApiModelProperty(value = "其他要求")
    private String remark;

    @ApiModelProperty(value = "模板内容")
    private String template;

    @ApiModelProperty(value = "文件标识")
    private List<String> reference;
}
