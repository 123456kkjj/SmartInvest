package com.grgbanking.wangdao.domain.param.apply;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;

/**
 * @author zting5
 * @description
 * @date 2023/8/29 14:05
 * @since
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
@Accessors(chain = true)
@ApiModel(value = "AuditApplyUserRequest", description = "审核用户入参")
public class AuditApplyUserRequest {
    /**
     * 用户id
     */
    @ApiModelProperty(value = "用户主键", required = true)
    @NotNull(message = "用户主键不能为空")
    private Long id;

    /**
     * 审核状态
     */
    @ApiModelProperty(value = "审核状态 0：待审核 1：审核通过 2：审核不通过", required = true)
    @NotNull(message = "审核状态")
    private Integer auditStatus;

    /**
     * 审核备注
     */
    @ApiModelProperty(value = "审核备注")
    private String remark;

}