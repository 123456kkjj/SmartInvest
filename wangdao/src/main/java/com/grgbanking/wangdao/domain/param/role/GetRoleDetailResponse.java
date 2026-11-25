package com.grgbanking.wangdao.domain.param.role;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @author lijiheng
 */
@Data
@Accessors(chain = true)
@ApiModel(value = "GetRoleDetailResponse", description = "角色详情查询结果")
public class GetRoleDetailResponse {

    @ApiModelProperty(value = "角色主键")
    private Long id;

    @ApiModelProperty(value = "角色名称")
    private String name;

    @ApiModelProperty(value = "角色编码")
    private String code;

    @ApiModelProperty(value = "角色状态（0正常 1停用）")
    private Short status;

    @ApiModelProperty(value = "描述")
    private String remark;

}
