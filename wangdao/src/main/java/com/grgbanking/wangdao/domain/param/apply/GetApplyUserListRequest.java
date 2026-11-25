package com.grgbanking.wangdao.domain.param.apply;

import com.grgbanking.wangdao.base.entity.PageQueryModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author zting5
 * @description
 * @date 2023/8/29 11:51
 * @since
 */
@Data
@Accessors(chain = true)
@ApiModel(value = "GetApplyUserListRequest", description = "申请用户列表入参")
public class GetApplyUserListRequest  extends PageQueryModel {

    /**
     * 账号
     */
    @ApiModelProperty(value = "账号")
    private String account;

    /**
     * 姓名
     */
    @ApiModelProperty(value = "姓名")
    private String username;

    /**
     * 审核状态
     */
    @ApiModelProperty(value = "审核状态 0：待审核 1：审核通过 2：审核不通过")
    private Byte auditStatus;

}