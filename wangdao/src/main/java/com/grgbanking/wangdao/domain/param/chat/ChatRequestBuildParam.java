package com.grgbanking.wangdao.domain.param.chat;

import com.alibaba.fastjson2.JSONArray;
import io.swagger.annotations.ApiModel;
import lombok.Data;

@Data
@ApiModel("问答请求构建参数")
public class ChatRequestBuildParam {

    private String requestId;

    private String modelCode;

    private JSONArray webContent;

    private JSONArray fileContent;
}
