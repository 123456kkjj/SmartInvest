package com.grgbanking.wangdao.domain.param.write.ai;

import com.alibaba.fastjson2.JSONObject;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("写作 - 文章生成 - 页面响应")
public class WriteArticleWebResp {
    /**
     * 问答响应
     */
    @ApiModelProperty("AI-响应")
    private JSONObject response;
    /**
     * 流水号
     */
    @ApiModelProperty("业务-流水号")
    private String chatNo;
    /**
     * 数据ID
     */
    @ApiModelProperty("业务-写作记录ID")
    private Long chatId;
}
