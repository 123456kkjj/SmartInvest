package com.grgbanking.wangdao.domain.param.magileai;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@ApiModel("民政救助助手问题参数")
@NoArgsConstructor
@AllArgsConstructor
public class ApiCivilRequest {

    @ApiModelProperty(value = "领域", required = true)
    private String department;

    @ApiModelProperty(value = "问题", required = true)
    private String question;

    @ApiModelProperty(value = "领域列表", required = true)
    private List<String> domain_list;

    @ApiModelProperty(value = "对话历史")
    private List<List<String>> history;
}