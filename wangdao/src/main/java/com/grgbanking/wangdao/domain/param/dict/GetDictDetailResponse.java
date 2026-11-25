package com.grgbanking.wangdao.domain.param.dict;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author lijiheng
 */
@Data
@Accessors(chain = true)
@ApiModel(value = "GetDeptDetailResponse", description = "字典详情查询结果")
public class GetDictDetailResponse {

    @ApiModelProperty(value = "字典主键")
    private Long id;

    @ApiModelProperty(value = "字典编码")
    private String dictCode;

    @ApiModelProperty(value = "字典名称")
    private String dictName;

    @ApiModelProperty(value = "字典项名称")
    private String itemName;

    @ApiModelProperty(value = "字典项值")
    private String itemValue;

    @ApiModelProperty(value = "序号")
    private Integer orderNum;

    @ApiModelProperty(value = "备注")
    private String remark;

}
