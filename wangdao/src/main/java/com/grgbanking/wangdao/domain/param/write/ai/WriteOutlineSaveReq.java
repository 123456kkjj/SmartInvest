package com.grgbanking.wangdao.domain.param.write.ai;

import com.alibaba.fastjson2.JSONArray;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
@ApiModel("写作 - 大纲保存 - 页面请求")
public class WriteOutlineSaveReq {

    @NotNull(message="[文档ID]不能为空")
    @ApiModelProperty(value = "文档ID", required = true)
    private Long docId;

    @ApiModelProperty(value = "AI-大纲", required = true)
    private JSONArray outline;

}
