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
@ApiModel(value = "CreateRoleRequest", description = "创建角色参数")
public class SaveRoleRequest {

    @ApiModelProperty(value = "角色名称", required = true)
    @NotBlank(message = "角色名称不能为空")
    private String name;

    @ApiModelProperty(value = "角色编码")
    @NotBlank(message = "角色编码不能为空")
    private String code;

    @ApiModelProperty(value = "描述")
    private String remark;

    @ApiModelProperty(value = "角色类型")
    private Long roleType;

    @ApiModelProperty(value = "显示顺序")
    private Long roleOrder;

    @ApiModelProperty(value = "角色状态（0正常 1停用）")
    private Short status;

    @ApiModelProperty(value = "是否默认到所有用户（admin才可设置）")
    private boolean defaultFlag;
}
