package com.grgbanking.wangdao.domain.param.dict;

import com.grgbanking.wangdao.base.entity.PageQueryModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @author lijiheng
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@ApiModel(value = "GetDictListRequest", description = "系统字典查询入参")
public class GetDictListRequest extends PageQueryModel {

    @ApiModelProperty(value = "字典编码")
    private String dictCode;

    @ApiModelProperty(value = "字典名称")
    private String dictName;

    @ApiModelProperty(value = "字典项名称")
    private String itemName;

    @ApiModelProperty(value = "字典项值")
    private String itemValue;
}
