package com.grgbanking.wangdao.domain.param.write.example;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

/**
 * @author huangliwen
 * @date 2025/6/5 9:56
 * @description: 范文库新增请求参数
 */

@ApiModel(value = "范文库新增请求参数")
@Data
public class WriteExampleArticleAddRequest {


    @ApiModelProperty(value = "二级分类id")
    @NotNull(message = "二级分类id不能为空")
    private Long subClassificationId;

    @ApiModelProperty(value = "范文标题")
    @NotEmpty(message = "范文标题不能为空")
    @Length(max = 100, message = "范文标题长度不能超过100字")
    private String writeTitle;

    @ApiModelProperty(value = "范文内容")
    @NotEmpty(message = "范文内容不能为空")
    @Length(max = 50000, message = "范文内容长度不能超过50000字")
    private String writeContent;


}
