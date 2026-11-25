package com.grgbanking.wangdao.domain.param.magileai;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @Description 算法模型参数
 * @Author ranyao
 * @Date 2023-06-27 8:50
 */
@Data
@ApiModel("AI助手API参数")
@NoArgsConstructor
@AllArgsConstructor
public class ApiAIRequest {

    @ApiModelProperty(value = "问题")
    private String question;

    @ApiModelProperty(value = "类型 button_id/question")
    private String type = "question";
}
