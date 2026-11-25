package com.grgbanking.wangdao.wudao.entity.vo.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @company 广州广电运通智能科技有限公司
 * @ClassName WDConfigDto
 * @Description
 * @Author xiaoma
 * @Date 2025/5/7 9:31
 * @Version 1.0
 */

@Data
@ApiModel("悟道配置信息删除请求对象")
public class WDConfigDeleteReq {

    @ApiModelProperty(value = "配置ID", required = true)
    @NotBlank(message = "配置ID不能为空")
    private String id;


}
