package com.grgbanking.wangdao.domain.param.write.proofread;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel("写作 - 文章校对 - 请求")
public class WriteProofreadAIResp {

    @ApiModelProperty(value = "响应码")
    private Integer code;

    @ApiModelProperty(value = "响应消息")
    private String messages;

    @ApiModelProperty(value = "AI校对后的全文内容（html格式）")
    private String full_content;

    @ApiModelProperty(value = "AI校对每个元素的修正结果")
    private List<WriteProofreadElementData> element_data;
}
