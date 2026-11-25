package com.grgbanking.wangdao.domain.param.log;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 操作日志
 * @author ryan
 * @version 1.0
 * @time 2023/10/13
 */
@Data
@ApiModel("操作日志保存参数")
public class OperationLogSaveRequest {
    @ApiModelProperty("操作描述")
    private String operation;
    @ApiModelProperty("请求URI")
    private String requestUri;
    @ApiModelProperty("请求方式")
    private String requestMethod;
    @ApiModelProperty("请求参数")
    private Object requestParams;
    @ApiModelProperty(value = "请求时长(毫秒)", required = true)
    private Integer requestTime;
    @ApiModelProperty("操作IP")
    private String ip;
    @ApiModelProperty("用户名")
    private String username;
    @ApiModelProperty(value = "帐号状态（0正常 1停用）", required = true)
    private Short status;
    @ApiModelProperty(value = "备注", hidden = true)
    private String remark;
}
