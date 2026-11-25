package com.grgbanking.wangdao.domain.param.write.template;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author huangliwen
 * @date 2025/6/24 10:14
 * @description:
 */

@Data
@ApiModel(value = "更新模板内容请求参数")
public class WriteTemplateContentUpdateRequest {

    @ApiModelProperty(value = "模板内容", required = true)
    private String templateContent;
}
