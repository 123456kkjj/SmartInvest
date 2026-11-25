package com.grgbanking.wangdao.domain.param.app;

import com.grgbanking.wangdao.domain.model.AppWDChatComment;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel("悟道会话详情响应")
public class WDConversationDetailResp {

    @ApiModelProperty("消息ID")
    private String message_id;

    @ApiModelProperty("用户输入 / 提问内容")
    private String query;

    @ApiModelProperty("回答消息内容")
    private String answer;

    @ApiModelProperty("文件列表")
    private List<WDConversationFileVO> files;

    @ApiModelProperty("会话创建时间")
    private String create_at;

    @ApiModelProperty("会话更新时间")
    private String update_at;

    @ApiModelProperty("评价信息")
    private AppWDChatComment commentInfo;

}
