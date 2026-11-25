package com.grgbanking.wangdao.domain.param.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @Description 问答推荐问题响应
 * @Author ranyao
 * @Date 2023-11-17 8:50
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("问答推荐问题响应")
public class ChatFaqVO {

    @NotBlank(message="[问题]不能为空")
    @ApiModelProperty("问题")
    private String faq;

    @ApiModelProperty("知识库")
    private String libraries;

    @ApiModelProperty("领域")
    private String department;

}
