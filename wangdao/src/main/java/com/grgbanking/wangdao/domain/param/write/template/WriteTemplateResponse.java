package com.grgbanking.wangdao.domain.param.write.template;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import com.grgbanking.wangdao.domain.param.file.GetFileInfoDetailResponse;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import net.minidev.json.annotate.JsonIgnore;

import java.util.List;

/**
 * @author huangliwen
 * @date 2025/6/6 13:44
 * @description: 写作模板响应VO
 */

@ApiModel(value = "写作模板响应VO")
@Data
public class WriteTemplateResponse {



    /*@ApiModelProperty(value = "一级分类id")
    private List<Long> classificationId;*/

    @ApiModelProperty(value = "二级分类id")
    private List<Long> subClassificationId;

    /*@ApiModelProperty(value = "一级分类名称")
    private List<String> classificationName;*/

    @ApiModelProperty(value = "二级分类名称")
    private List<String> subClassificationName;

    @JsonIgnore
    private String templateClassificationNames;

    @JsonIgnore
    private String templateClassificationIds;


    @ApiModelProperty(value = "模板名称")
    private String templateName;

    @ApiModelProperty(value = "模板内容")
    private String templateContent;

    @ApiModelProperty(value = "素材模板解析内容")
    private String templateParseContent;

    @ApiModelProperty(value = "缩略图信息")
    private String previewPicUrl;

    @ApiModelProperty(value = "文件id")
    private Long fileId;


    @ApiModelProperty(value = "文件信息")
    private GetFileInfoDetailResponse fileInfo;


    public void setTemplateClassificationIds(String sentenceClassificationIds) {
        this.templateClassificationIds = sentenceClassificationIds;
        if(StrUtil.isNotEmpty(sentenceClassificationIds)){
            List<String> split = StrUtil.split(sentenceClassificationIds, StrUtil.C_COMMA);
            this.subClassificationId = Convert.toList(Long.class, split);
        }
    }

    public void setTemplateClassificationNames(String sentenceClassificationNames) {
        this.templateClassificationNames = sentenceClassificationNames;
        if(StrUtil.isNotEmpty(sentenceClassificationNames)){
            this.subClassificationName = StrUtil.split(sentenceClassificationNames, StrUtil.C_COMMA);
        }
    }



}
