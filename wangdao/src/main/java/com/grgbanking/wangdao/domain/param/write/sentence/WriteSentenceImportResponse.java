package com.grgbanking.wangdao.domain.param.write.sentence;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author huangliwen
 * @date 2025/6/4 14:35
 * @description: 批量导入结果类
 */
@Data
@ApiModel("批量导入结果类")
public class WriteSentenceImportResponse {

    @ApiModelProperty("总条数")
    private int total;

    @ApiModelProperty("成功条数")
    private int success;

    @ApiModelProperty("失败条数")
    private int fail;

    @ApiModelProperty("失败列表")
    private List<WriteSentenceImportFail> failList;
}
