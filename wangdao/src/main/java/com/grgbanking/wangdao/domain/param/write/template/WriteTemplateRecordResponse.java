package com.grgbanking.wangdao.domain.param.write.template;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author huangliwen
 * @date 2025/6/11 11:37
 * @description:
 */

@ApiModel(value = "模板库前台返回VO类")
@Data
public class WriteTemplateRecordResponse {

    @ApiModelProperty(value = "模板ID")
    private Long id;

    @ApiModelProperty(value = "模板名称")
    private String templateName;

    @ApiModelProperty(value = "缩略图url")
    private String PreviewPicUrl;

}
