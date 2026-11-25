package com.grgbanking.wangdao.domain.param.chat;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Set;

@Data
@ApiModel("模型问答参数")
public class BotQuestionRequest {

    @NotNull(message = "[模型主键]不能为空")
    @ApiModelProperty(value = "模型主键", required = true)
    private Long botId;

    @ApiModelProperty(value = "问题", required = true)
    private String question;

    @ApiModelProperty(value = "流水号")
    private String chatNo;

    @ApiModelProperty(value = "button_id/question 发送语句还是点击引导按钮")
    private String type;

    @ApiModelProperty(value = "是否不保存数据， 默认false：需要保存， true为不保存数据")
    private boolean noSave;

    @ApiModelProperty(value = "需编辑的问答ID，默认为空")
    private Long editId;

    @ApiModelProperty(value = "是否深度思考")
    private boolean deepThinkFlag;

    @ApiModelProperty(value = "是否联网搜索")
    private boolean webSearchFlag;

    @ApiModelProperty(value = "文件ID列表")
    private Set<Long> fileIds;

}
