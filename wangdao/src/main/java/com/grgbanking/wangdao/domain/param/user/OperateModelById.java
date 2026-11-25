package com.grgbanking.wangdao.domain.param.user;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
@Data
@ApiModel("根据主键id删除")
public class OperateModelById {

    @ApiModelProperty(value = "id",required = true)
    @NotNull(message = "id不能为空")
    private Long id;

}
