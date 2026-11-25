package com.grgbanking.wangdao.domain.param.write.proofread;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("写作 - 文章校对 - 修正结果")
public class WriteProofreadElementData {

    @ApiModelProperty(value = "错误类型")
    private String type;

    @ApiModelProperty(value = "原始文本")
    private String origin_text;

    @ApiModelProperty(value = "校对后的文本")
    private String update_text;

    @ApiModelProperty(value = "校对的唯一标识符")
    private String check_id;
}
