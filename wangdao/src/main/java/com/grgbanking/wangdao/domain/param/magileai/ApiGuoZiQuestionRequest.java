package com.grgbanking.wangdao.domain.param.magileai;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description 算法模型参数
 * @Author ranyao
 * @Date 2023-06-27 8:50
 */
@Data
@ApiModel("国资AI助手问题参数")
@NoArgsConstructor
@AllArgsConstructor
public class ApiGuoZiQuestionRequest {

    @ApiModelProperty(value = "问题", required = true)
    private String content;

    @ApiModelProperty(value = "类型 button_id/question", required = true)
    private String type;

    @ApiModelProperty("置信度阈值")
    private Float threshold;
}
