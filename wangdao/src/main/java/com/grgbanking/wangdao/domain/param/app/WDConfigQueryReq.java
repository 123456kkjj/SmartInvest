package com.grgbanking.wangdao.domain.param.app;

import com.grgbanking.wangdao.base.entity.PageQueryModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel("悟道应用查询入参")
public class WDConfigQueryReq extends PageQueryModel implements Serializable {
    @ApiModelProperty("应用名称")
    private String appName;

    @ApiModelProperty("appid")
    private String appid;

}
