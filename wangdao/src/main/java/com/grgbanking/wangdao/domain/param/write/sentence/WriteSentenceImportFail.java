package com.grgbanking.wangdao.domain.param.write.sentence;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author huangliwen
 * @date 2025/6/4 14:48
 * @description: 金句导入结果失败详情
 */

@Data
@ApiModel(value = "WriteSentenceImportFail", description = "金句导入结果失败详情")
public class WriteSentenceImportFail {

    @ApiModelProperty(value = "导入失败的行数据")
    private WriteSentenceExcelDTO rowData;

    @ApiModelProperty(value = "失败原因")
    private String reason;
}
