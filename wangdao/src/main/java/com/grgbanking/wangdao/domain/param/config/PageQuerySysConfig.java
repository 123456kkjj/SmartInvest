package com.grgbanking.wangdao.domain.param.config;

import com.grgbanking.wangdao.base.entity.PageQueryModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel("分页查询系统配置")
public class PageQuerySysConfig  extends PageQueryModel implements Serializable {

    @ApiModelProperty(value = "编码")
    private String paramCode;

    @ApiModelProperty(value = "配置类型【0-系统内置 1-自定义】")
    private Integer paramType;

    @ApiModelProperty(value = "状态【0正常，1异常】")
    private Integer status;

    @ApiModelProperty(value = "备注信息")
    private Short remark;
}
