package com.grgbanking.wangdao.domain.param.magileai;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @Description 算法模型参数
 * @Author ranyao
 * @Date 2023-06-27 8:50
 */
@Data
@ApiModel("通用大模型参数")
@NoArgsConstructor
@AllArgsConstructor
public class ApiCommonRequest {

    @NotBlank(message="[问题]不能为空")
    @ApiModelProperty("问题")
    private String question;

    @ApiModelProperty(value = "对话历史")
    private List<List<String>> history;
}
