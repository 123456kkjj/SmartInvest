package com.grgbanking.wangdao.domain.param.chat;

import com.alibaba.fastjson2.JSONArray;
import com.grgbanking.wangdao.domain.param.file.FileDataDTO;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.List;

/**
 * @Description TODO
 * @Author ranyao
 * @Date 2025-03-27 14:44
 */
@Data
@ApiModel("模型问答prompt内容")
public class BotPromptDTO {

    private JSONArray webContent;

    private JSONArray fileContent;

    private List<FileDataDTO> fileDataList;
}
