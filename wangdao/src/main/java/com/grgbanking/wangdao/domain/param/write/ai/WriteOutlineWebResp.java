package com.grgbanking.wangdao.domain.param.write.ai;

import com.alibaba.fastjson2.JSONArray;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("写作 - 大纲生成 - 页面响应")
public class WriteOutlineWebResp {

    @ApiModelProperty("文档ID")
    private Long docId;

    @ApiModelProperty("树形大纲")
    private JSONArray response;
}
