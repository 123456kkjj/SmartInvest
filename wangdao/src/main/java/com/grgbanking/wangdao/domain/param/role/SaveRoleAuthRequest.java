package com.grgbanking.wangdao.domain.param.role;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.util.Set;

@Data
@Accessors(chain = true)
@ApiModel(value = "SaveRoleAuthRequest", description = "角色-应用权限参数")
public class SaveRoleAuthRequest {

    @ApiModelProperty(value = "角色id")
    @NotNull
    private Long roleId;

    @ApiModelProperty(value = "助手id数组")
    private Set<Long> assistantIds;

    @ApiModelProperty(value = "模型id数组")
    private Set<Long> botIds;

    @ApiModelProperty(value = "悟道应用id数组")
    private Set<Long> wdIds;
}


