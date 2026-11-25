package com.grgbanking.wangdao.domain.param.role;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author tlm
 */

@Data
@ApiModel(value = "GetMenuIdListByRoleIdResponse", description = "指定角色的可用菜单id查询结果")
public class GetMenuIdListByRoleIdResponse {

    @ApiModelProperty(value = "菜单id")
    private Long menuId;
}
