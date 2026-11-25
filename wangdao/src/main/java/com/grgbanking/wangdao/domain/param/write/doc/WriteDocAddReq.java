package com.grgbanking.wangdao.domain.param.write.doc;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author huangliwen
 * @date 2025/6/20 15:33
 * @description:
 */

@ApiModel(value = "模板-文档档新增请求参数")
@Data
public class WriteDocAddReq {

    @ApiModelProperty(value = "标题")
    @NotNull(message = "标题不能为空")
    private String title;

    @ApiModelProperty(value = "内容")
    private String content;
}
