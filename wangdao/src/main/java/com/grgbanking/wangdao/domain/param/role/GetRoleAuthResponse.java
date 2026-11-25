package com.grgbanking.wangdao.domain.param.role;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.util.Set;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Accessors(chain = true)
@ApiModel(value = "GetRoleAuthResponse", description = "角色-[助手/模型]权限响应")
public class GetRoleAuthResponse {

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

