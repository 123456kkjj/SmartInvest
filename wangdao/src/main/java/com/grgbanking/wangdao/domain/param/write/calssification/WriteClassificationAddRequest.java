package com.grgbanking.wangdao.domain.param.write.calssification;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotEmpty;

/**
 * @author huangliwen
 * @date 2025/6/3 13:52
 * @description: 新增分类请求参数
 */
@ApiModel(value = "新增分类请求参数")
@Data
public class WriteClassificationAddRequest {


    @ApiModelProperty(value = "一级分类名称", required = true)
    @Length(max = 50, message = "分类名称长度不能超过50")
    @NotEmpty(message = "一级分类名称不能为空")
    private String classificationName;

    @ApiModelProperty(value = "二级分类名称", required = true)
    @Length(max = 50, message = "分类名称长度不能超过50")
    @NotEmpty(message = "二级分类名称不能为空")
    private String subClassificationName;


    @ApiModelProperty(value = "分类类型(1-金句 2-范文)")
    private Integer classificationType;


}
