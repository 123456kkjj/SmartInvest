package com.grgbanking.wangdao.domain.param.chat;

import com.grgbanking.wangdao.domain.model.ChatAssistant;
import com.grgbanking.wangdao.domain.model.ChatBot;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description TODO
 * @Author ranyao
 * @Date 2025-03-27 14:44
 */
@Data
@ApiModel("模型问答prompt参数")
public class BotStreamParam {

    public BotStreamParam(ChatBot app) {
        this.modelCode = app.getModelCode();
        this.deepThinkFlag = app.isDeepThinkFlag();
        this.deepThinkUrl = app.getDeepThinkUrl();
        this.webSearchFlag = app.isWebSearchFlag();
        this.fileTransferFlag = app.isFileTransferFlag();
        this.textCheckFlag = app.isTextCheckFlag();
    }

    public BotStreamParam(ChatAssistant app) {
        this.modelCode = app.getModelCode();
        this.deepThinkFlag = app.isDeepThinkFlag();
        this.deepThinkUrl = app.getDeepThinkUrl();
        this.webSearchFlag = app.isWebSearchFlag();
        this.fileTransferFlag = app.isFileTransferFlag();
        this.textCheckFlag = app.isTextCheckFlag();
    }

    private String modelCode;

    @ApiModelProperty("是否支持深度思考")
    private boolean deepThinkFlag;

    @ApiModelProperty("深度思考地址")
    private String deepThinkUrl;

    @ApiModelProperty("是否支持联网搜索")
    private boolean webSearchFlag;

    @ApiModelProperty("是否支持文件解析")
    private boolean fileTransferFlag;

    @ApiModelProperty("是否进行文本风险检测")
    private boolean textCheckFlag;
}
