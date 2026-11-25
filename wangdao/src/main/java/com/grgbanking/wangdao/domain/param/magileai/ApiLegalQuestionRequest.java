package com.grgbanking.wangdao.domain.param.magileai;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description 法务风控助手问题参数
 * @Author ranyao
 * @Date 2023-11-10 8:50
 */
@Data
@ApiModel("法务风控助手问题参数")
@NoArgsConstructor
@AllArgsConstructor
public class ApiLegalQuestionRequest {

    @ApiModelProperty(value = "问题", required = true)
    private String question;

    @ApiModelProperty(value = "领域列表", required = true)
    private List<String> domain_list;

    @ApiModelProperty(value = "对话历史")
    private List<List<String>> history;

    @ApiModelProperty(value = "模型编码")
    private String model_code;
}
