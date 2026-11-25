package com.grgbanking.wangdao.domain.param.role;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author lijiheng
 */
@Data
@Accessors(chain = true)
@ApiModel(value = "GetRoleListResponse", description = "角色列表查询结果")
public class GetRoleListResponse {

    @ApiModelProperty(value = "角色主键")
    private Long id;

    @ApiModelProperty(value = "角色名称")
    private String name;

    @ApiModelProperty(value = "角色编码")
    private String code;

}
