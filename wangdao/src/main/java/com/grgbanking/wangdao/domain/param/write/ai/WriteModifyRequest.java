package com.grgbanking.wangdao.domain.param.write.ai;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("写作 - 文章润色 - 请求")
public class WriteModifyRequest {

    @ApiModelProperty(value = "选定文本内容", required = true)
    private String text;

    @ApiModelProperty(value = "选定文本的上文", required = true)
    private String pre_text;

    @ApiModelProperty(value = "选定文本的下文", required = true)
    private String next_text;

    @ApiModelProperty(value = "写作任务类型 续写con，缩短shk，扩写exp，润色mod，自定义cus", required = true)
    private String type;

    @ApiModelProperty(value = "任务附加信息")
    private Object add_on;

}
