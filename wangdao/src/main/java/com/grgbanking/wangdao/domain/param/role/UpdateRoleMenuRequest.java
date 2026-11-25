package com.grgbanking.wangdao.domain.param.role;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;

/**
 * @author tlm
 * @date 2024/11/07
 */
@Data
@Accessors(chain = true)
@ApiModel(value = "updateRoleMenuRequest", description = "编辑角色-菜单参数")
public class UpdateRoleMenuRequest {

    @ApiModelProperty(value = "角色id")
    @NotNull
    private Long roleId;

    @ApiModelProperty(value = "菜单id数组")
    private Long[] menuIds;
}
