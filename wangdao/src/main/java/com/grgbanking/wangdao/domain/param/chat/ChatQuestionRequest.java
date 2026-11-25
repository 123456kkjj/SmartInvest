package com.grgbanking.wangdao.domain.param.chat;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;
import java.util.Set;

/**
 * @Description 问答参数
 * @Author ranyao
 * @Date 2023-06-27 8:50
 */
@Data
@ApiModel("问答参数")
public class ChatQuestionRequest {

    //@NotNull(message = "[助手主键]不能为空")
    @ApiModelProperty(value = "[助手问答时使用] 助手主键")
    private Long modelId;

    //@NotNull(message = "[模型主键]不能为空")
    @ApiModelProperty(value = "[模型问答时使用] 模型主键")
    private Long botId;

    // @NotBlank(message = "[问题]不能为空")
    @ApiModelProperty(value = "问题", required = true)
    private String question;

    @ApiModelProperty(value = "流水号")
    private String chatNo;

    @ApiModelProperty(value = "button_id/question 发送语句还是点击引导按钮")
    private String type;

    @ApiModelProperty(value = "是否不保存数据， 默认false：需要保存， true为不保存数据")
    private boolean noSave;

    @ApiModelProperty(value = "上次记录的id， 默认null：不刷新， 否则为刷新")
    private Long hiddenId;

    @ApiModelProperty(value = "需编辑的问答ID，默认为空")
    private Long editId;

    @ApiModelProperty("领域列表, [法务助手]使用")
    private List<String> domainList;

    @ApiModelProperty("领域字段")
    private String department;

    @ApiModelProperty(value = "请求类型，1：问数据，2：问知识")
    private String reqType;

    @ApiModelProperty(value = "助手类型，7：GI智能问答助手")
    private Integer modelType;

    @ApiModelProperty(value = "是否深度思考")
    private boolean deepThinkFlag;

    @ApiModelProperty(value = "是否联网搜索")
    private boolean webSearchFlag;

    @ApiModelProperty(value = "文件ID列表")
    private Set<Long> fileIds;
}
