package com.grgbanking.wangdao.domain.param.role;

import com.grgbanking.wangdao.base.entity.PageQueryModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("角色分页查询入参模型")
public class PageQueryRole extends PageQueryModel implements Serializable {

    @ApiModelProperty(value = "角色名称")
    private String name;

    @ApiModelProperty(value = "角色编码")
    private String code;

    @ApiModelProperty(value = "描述")
    private String remark;

    @ApiModelProperty(value = "角色类型")
    private Long roleType;

    @ApiModelProperty(value = "显示顺序")
    private Long roleOrder;

    @ApiModelProperty(value = "角色状态（0正常 1停用）")
    private Short status;
}
