package com.grgbanking.wangdao.domain.param.login;

import com.grgbanking.wangdao.base.entity.PageQueryModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
@Data
@ApiModel("登录日志分页查询入参模型")
public class GetLoginLogListRequest extends PageQueryModel implements Serializable {
    @ApiModelProperty("ip")
    private String ip;

    @ApiModelProperty("状态 0：成功 1:失败")
    private Integer status;

    @ApiModelProperty("登录方式 1-电脑 2-微信")
    private Integer way;

    @ApiModelProperty("消息")
    private String remark;

    @ApiModelProperty("用户名")
    private String username;
}
