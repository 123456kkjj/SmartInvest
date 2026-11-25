package com.grgbanking.wangdao.domain.param.login;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
@ApiModel("登录日志返回模型")
@Data
public class SysLoginLogModel implements Serializable {
    @ApiModelProperty("id")
    private Long id;
    @ApiModelProperty("状态 0：成功 1:失败")
    private Short status;
    @ApiModelProperty("IP地址")
    private String ip;
    @ApiModelProperty("用户名")
    private String username;
    @ApiModelProperty("登录时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime loginTime;
    @ApiModelProperty("登录方式 1-电脑 2-微信")
    private Integer way;
    @ApiModelProperty("备注")
    private String remark;
}
