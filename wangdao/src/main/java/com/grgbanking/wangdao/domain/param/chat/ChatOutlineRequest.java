package com.grgbanking.wangdao.domain.param.chat;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @Description 大纲生成参数
 * @Author ranyao
 * @Date 2023-06-27 8:50
 */
@Data
@ApiModel("文档大纲参数")
public class ChatOutlineRequest {

    /**
     * 助手主键
     */
    @NotNull(message = "[助手主键]不能为空")
    @ApiModelProperty(value = "业务-助手主键", required = true)
    private Long modelId;

    /**
     * 问题
     */
    @NotBlank(message="[标题]不能为空")
    @ApiModelProperty(value = "AI-标题", required = true)
    private String title;
    /**
     * 操作类型
     */
    @ApiModelProperty(value = "AI-摘要")
    private String summary;

    //@NotNull(message = "[模板]不能为空")
    @ApiModelProperty(value = "模板", required = true)
    private Object model;
}
