package com.grgbanking.wangdao.domain.param.write.template;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author huangliwen
 * @date 2025/6/6 13:41
 * @description: 写作模板新增请求参数
 */

@ApiModel(value = "写作模板新增请求参数")
@Data
public class WriteTemplateAddRequest {

    @ApiModelProperty(value = "二级分类id")
    // @NotNull(message = "模板分类不能为空")
    // @NotEmpty(message = "模板分类不能为空")
    private List<Long> subClassificationId;

    @ApiModelProperty(value = "模板文件id")
    @NotNull(message = "模板文件不能为空")
    private Long fileId;

    @ApiModelProperty(value = "预览图片文件url")
    private String previewPicUrl;

    @ApiModelProperty(value =  "素材模板解析内容")
    private String templateParseContent;

    @ApiModelProperty(value = "模板名称")
    @NotNull(message = "模板名称不能为空")
    private String templateName;

    @ApiModelProperty(value = "模板内容")
    private String templateContent;

}
