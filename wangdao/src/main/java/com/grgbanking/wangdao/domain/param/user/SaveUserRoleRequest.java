package com.grgbanking.wangdao.domain.param.user;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author tlm
 * @date 2024/11/07
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@ApiModel("修改指定用户角色")
public class SaveUserRoleRequest {

    @ApiModelProperty(value = "用户主键")
    private Long userId;

    @ApiModelProperty(value = "需要修改的角色id")
    private List<Long> roleIds;
}
