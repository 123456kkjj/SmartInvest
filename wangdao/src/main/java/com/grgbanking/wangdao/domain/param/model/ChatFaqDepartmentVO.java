package com.grgbanking.wangdao.domain.param.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("民政救助助手 - 领域 - 响应")
public class ChatFaqDepartmentVO {

    @ApiModelProperty("领域")
    private String department;

}
