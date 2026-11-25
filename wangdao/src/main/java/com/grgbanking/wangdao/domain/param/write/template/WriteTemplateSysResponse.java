package com.grgbanking.wangdao.domain.param.write.template;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import net.minidev.json.annotate.JsonIgnore;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author huangliwen
 * @date 2025/6/9 8:47
 * @description:
 */
@ApiModel(value = "写作模板后台管理响应参数")
@Data
public class WriteTemplateSysResponse {

    @ApiModelProperty(value = "模板ID")
    private Long templateId;


    @ApiModelProperty(value = "二级分类id")
    private List<Long> subClassificationId;


    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createTime;

    @ApiModelProperty(value = "模板名称")
    private String templateName;

    @ApiModelProperty(value = "二级分类名称")
    private List<String> subClassificationName;

    @JsonIgnore
    private String templateClassificationNames;

    @JsonIgnore
    private String templateClassificationIds;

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
