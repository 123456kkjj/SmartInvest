package com.grgbanking.wangdao.domain.param.dict;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author lijiheng
 */
@Data
@Accessors(chain = true)
@ApiModel(value = "SaveDictRequest", description = "系统字典保存请求入参")
public class SaveDictRequest {

    @ApiModelProperty(value = "字典编码", required = true)
    @NotBlank(message = "字典编码不能为空")
    private String dictCode;

    @ApiModelProperty(value = "字典名称", required = true)
    @NotBlank(message = "字典名称不能为空")
    private String dictName;

    @ApiModelProperty(value = "字典项名称", required = true)
    @NotBlank(message = "字典项名称不能为空")
    private String itemName;

    @ApiModelProperty(value = "字典项值", required = true)
    @NotBlank(message = "字典项值不能为空")
    private String itemValue;

    @ApiModelProperty(value = "序号", required = true)
    @NotNull(message = "字典项值不能为空")
    private Integer orderNum;

    @ApiModelProperty(value = "备注")
    private String remark;
}
