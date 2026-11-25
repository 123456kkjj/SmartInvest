package com.grgbanking.wangdao.domain.param.role;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @author lijiheng
 */
@Data
@Accessors(chain = true)
@ApiModel(value = "UpdateRoleRequest", description = "编辑角色参数")
public class UpdateRoleRequest {

    @ApiModelProperty(value = "角色名称", required = true)
    @NotBlank(message = "角色名称不能为空")
    private String name;

    @ApiModelProperty(value = "角色编码", required = true)
    @NotBlank(message = "角色编码不能为空")
    private String code;

    @ApiModelProperty(value = "描述")
    private String remark;

    @ApiModelProperty(value = "模型ID列表")
    private List<Long> modeIdList;
}
