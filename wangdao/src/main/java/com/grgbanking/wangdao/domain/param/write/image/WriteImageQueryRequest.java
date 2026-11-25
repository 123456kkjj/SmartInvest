package com.grgbanking.wangdao.domain.param.write.image;

import com.grgbanking.wangdao.base.entity.PageQueryModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
@ApiModel(value = "图片查询请求")
public class WriteImageQueryRequest extends PageQueryModel {

    @NotNull(message = "图库id不能为空")
    @ApiModelProperty(value = "图库id", required = true)
    private Long libraryId;
}