package com.grgbanking.wangdao.domain.param.write.template;

import com.alibaba.fastjson2.JSONArray;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("写作 - 基于模板写作 - 算法请求")
public class WriteTemplateWatchAIReq {

    @ApiModelProperty(value = "文章标题", required = true)
    private String title;

    @ApiModelProperty(value = "全文生成的结果", required = true)
    private String content;

    @ApiModelProperty(value = "解析后的模板")
    private JSONArray template;

}
