package com.grgbanking.wangdao.domain.param.model;

import com.grgbanking.wangdao.base.entity.PageQueryModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel("问答模型分页查询入参")
public class PageQueryChatBot extends PageQueryModel implements Serializable {
    @ApiModelProperty("模型名称")
    private String modelName;

    @ApiModelProperty("模型类型")
    private Integer modelType;

}
