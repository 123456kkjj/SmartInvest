package com.grgbanking.wangdao.domain.param.chat;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.List;

/**
 * @Description TODO
 * @Author ranyao
 * @Date 2025-03-27 14:44
 */
@Data
@ApiModel("模型问答tokenize参数")
public class BotTokenizeParam {

    private String modelCode;

    private String question;

    private String tokenizeCheckUrl;

    private Integer tokenizeCheckLimit;

    private List<String> contentList;
}
