package com.grgbanking.wangdao.domain.param.write.template;

import com.grgbanking.wangdao.base.entity.PageQueryModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import net.minidev.json.annotate.JsonIgnore;

/**
 * @author huangliwen
 * @date 2025/6/6 13:41
 * @description: 写作模板查询请求参数
 */

@ApiModel(value = "写作模板查询请求参数")
@Data
public class WriteTemplateQueryRequest extends PageQueryModel {

    @ApiModelProperty("二级分类id")
    private Long subClassificationId;


    @ApiModelProperty("关键字")
    private String keyword;

    @JsonIgnore
    @ApiModelProperty(value = "用户id")
    private Long userId;

    @ApiModelProperty(value = "一级分类id")
    private Long classificationId;


}
