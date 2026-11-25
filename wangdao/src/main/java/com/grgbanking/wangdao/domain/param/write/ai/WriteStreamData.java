package com.grgbanking.wangdao.domain.param.write.ai;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("写作 - 流式响应 - 数据")
public class WriteStreamData {

    public WriteStreamData(String writeId) {
        this.writeId = writeId;
    }

    public WriteStreamData(String writeId, Long docId) {
        this.writeId = writeId;
        this.docId = docId;
    }

    public WriteStreamData(String writeId, Long docId, Long chatId) {
        this.writeId = writeId;
        this.docId = docId;
        this.chatId = chatId;
    }

    @ApiModelProperty("业务号")
    private String writeId;

    @ApiModelProperty("问答ID")
    private Long docId;

    @ApiModelProperty("聊天记录ID")
    private Long chatId;

    @ApiModelProperty("消息")
    private String msg;
}
