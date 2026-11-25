package com.grgbanking.wangdao.domain.model;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.grgbanking.wangdao.base.entity.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 操作日志
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
@Data
@TableName("sys_operation_log")
public class SysLogOperation extends BaseEntity implements Serializable {
    /** id */
    @TableId
    private Long id;
    /** 操作描述 */
    @ApiModelProperty("操作描述")
    private String operation;
    /** 请求URI */
    @ApiModelProperty("请求URI")
    private String requestUri;
    /** 请求方式 */
    @ApiModelProperty("请求方式")
    private String requestMethod;
    /** 请求参数 */
    @ApiModelProperty("请求参数")
    private String requestParams;
    /** 请求时长(毫秒) */
    @ApiModelProperty("请求时长")
    private Integer requestTime;
    /** 操作IP */
    @ApiModelProperty("请求IP")
    private String ip;
    /** 用户名 */
    @ApiModelProperty("操作者")
    private String username;
    /** 帐号状态（0正常 1停用） */
    @ApiModelProperty("帐号状态（0正常 1停用）")
    private Short status;
    /** 备注 */
    @ApiModelProperty("备注")
    private String remark;
}
