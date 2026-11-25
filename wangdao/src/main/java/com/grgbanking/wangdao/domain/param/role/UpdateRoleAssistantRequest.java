package com.grgbanking.wangdao.domain.param.role;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.util.Set;

/**
 * @author futikang
 */
@Data
@Accessors(chain = true)
@ApiModel(value = "updateRoleAssistantRequest", description = "编辑角色-助手参数")
public class UpdateRoleAssistantRequest {

    @ApiModelProperty(value = "角色id")
    @NotNull
    private Long roleId;

    @ApiModelProperty(value = "助手id数组")
    private Set<Long> assistantIds;

    @ApiModelProperty(value = "是否应用到所有用户（admin才能操作）")
    private boolean applyAllUser;
}

