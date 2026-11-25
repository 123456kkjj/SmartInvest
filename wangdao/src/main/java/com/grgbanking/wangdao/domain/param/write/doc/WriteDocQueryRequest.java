package com.grgbanking.wangdao.domain.param.write.doc;

import com.grgbanking.wangdao.base.entity.PageQueryModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("写作 - 文档 - 查询请求")
public class WriteDocQueryRequest extends PageQueryModel {

    @ApiModelProperty(value = "标题", required = true)
    private String title;

}
