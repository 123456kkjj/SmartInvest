package com.grgbanking.wangdao.domain.param.write.image;

import com.grgbanking.wangdao.base.entity.PageQueryModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "图片库查询请求")
public class WriteImageLibraryQueryRequest extends PageQueryModel {

    @ApiModelProperty(value = "图库名称关键字")
    private String keyword;
}