package com.grgbanking.wangdao.domain.param.log;

import com.grgbanking.wangdao.base.entity.PageQueryModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 操作日志
 * @author ryan
 * @version 1.0
 * @time 2023/10/13
 */
@Data
@ApiModel("操作日志保存分页参数")
public class GetOperationLogListRequest extends PageQueryModel implements Serializable {
    @ApiModelProperty("操作描述")
    private String operation;
    @ApiModelProperty("请求URI")
    private String requestUri;
    @ApiModelProperty("请求方式")
    private String requestMethod;
    @ApiModelProperty("操作IP")
    private String ip;
    @ApiModelProperty("用户名")
    private String username;
    @ApiModelProperty("帐号状态（0正常 1停用）")
    private Short status;
}
