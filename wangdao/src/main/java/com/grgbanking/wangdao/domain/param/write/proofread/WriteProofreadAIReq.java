package com.grgbanking.wangdao.domain.param.write.proofread;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel("写作 - 文章校对 - 请求")
public class WriteProofreadAIReq {

    @ApiModelProperty(value = "选定文本内容", required = true)
    private String text;

    @ApiModelProperty(value = "需要校对的错误类型的列表")
    private List<WriteProofreadSaveReq> check_list;

}
