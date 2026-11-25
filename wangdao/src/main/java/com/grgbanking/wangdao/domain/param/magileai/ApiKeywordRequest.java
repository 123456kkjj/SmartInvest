package com.grgbanking.wangdao.domain.param.magileai;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description 算法模型参数
 * @Author ranyao
 * @Date 2023-06-27 8:50
 */
@Data
@ApiModel("国资AI助手关键词参数")
@NoArgsConstructor
@AllArgsConstructor
public class ApiKeywordRequest {

    @ApiModelProperty(value = "要查找的关键词", required = true)
    private String keyword;

    @ApiModelProperty(value = "请求类型，'data'：问数据，'policy'：问知识")
    private String type;

    @ApiModelProperty(value = "0：模糊查找 1：精确查找", required = true)
    private Integer keyword_search;

    @ApiModelProperty(value = "问题查找领域 目前固定为'guozi'", required = true)
    private String domain = "guozi";

    @ApiModelProperty(value = "助手细分领域")
    private String department;

    @ApiModelProperty("领域列表")
    private List<String> domain_list;

    @ApiModelProperty("模型编码")
    private String model_code;
}
