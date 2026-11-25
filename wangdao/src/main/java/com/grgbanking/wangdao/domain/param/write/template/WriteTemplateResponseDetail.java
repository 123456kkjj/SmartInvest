package com.grgbanking.wangdao.domain.param.write.template;

import com.grgbanking.wangdao.domain.param.file.GetFileInfoDetailResponse;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author huangliwen
 * @date 2025/6/9 16:19
 * @description:
 */
@ApiModel(value = "模板响应详情")
@Data
public class WriteTemplateResponseDetail {

    @ApiModelProperty(value = "模板ID")
    private Long id;

    @ApiModelProperty(value = "文件信息")
    private GetFileInfoDetailResponse fileInfo;

    @ApiModelProperty(value = "模板内容")
    private String templateContent;

    @ApiModelProperty(value = "素材模板解析内容")
    private String templateParseContent;

    @ApiModelProperty(value = "一级分类id")
    private Long classificationId;

    @ApiModelProperty(value = "二级分类id")
    private Long subClassificationId;

    @ApiModelProperty(value = "一级分类名称")
    private String classificationName;

    @ApiModelProperty(value = "二级分类名称")
    private String subClassificationName;

    @ApiModelProperty(value = "缩略图信息")
    private String previewPicUrl;

}
