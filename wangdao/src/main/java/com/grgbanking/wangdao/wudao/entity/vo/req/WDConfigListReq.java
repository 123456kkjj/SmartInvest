package com.grgbanking.wangdao.wudao.entity.vo.req;

import com.grgbanking.wangdao.base.entity.PageQueryModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @company 广州广电运通智能科技有限公司
 * @ClassName WDConfigDto
 * @Description
 * @Author xiaoma
 * @Date 2025/5/7 9:31
 * @Version 1.0
 */

@Data
@ApiModel("悟道配置信息查询请求对象")
public class WDConfigListReq extends PageQueryModel {

    /**
     * 应用名称
     */
    @ApiModelProperty(value = "应用名称")
    private String name;





}
