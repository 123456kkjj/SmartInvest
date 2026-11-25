package com.grgbanking.wangdao.domain.param.write.calssification;

import com.grgbanking.wangdao.base.entity.PageQueryModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author huangliwen
 * @date 2025/6/3 13:34
 * @description:
 */

@ApiModel(value = "写作分类查询请求参数")
@Data
public class WriteClassificationQueryRequest extends PageQueryModel {

    @ApiModelProperty(value = "分类类型(1-金句，2-范文)")
    private Integer classificationType;

}
