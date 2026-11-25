package com.grgbanking.wangdao.domain.param.apply;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.util.List;


@Data
@Accessors(chain = true)
@ApiModel(value = "BatchAuditRequest", description = "批量审核申请入参")
public class BatchAuditRequest {

    @ApiModelProperty(value = "申请主键列表", required = true)
    @NotNull(message = "申请主键不能为空")
    private List<Long> idList;

    @ApiModelProperty(value = "审核状态 0：待审核 1：审核通过 2：审核不通过", required = true)
    @NotNull(message = "审核状态")
    private Integer auditStatus;

    @ApiModelProperty(value = "审核备注")
    private String remark;

}