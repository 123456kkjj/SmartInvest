package com.grgbanking.wangdao.wudao.entity.dto;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonAlias;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @company 广州广电运通智能科技有限公司
 * @ClassName SendMsgDto
 * @Description
 * @Author xiaoma
 * @Date 2025/4/30 13:57
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SendMsgDto<T> {

    @ApiModelProperty("用户id")
    @Alias("user_id")
    private String user_id;

    @ApiModelProperty("会话id")
    @Alias("conversation_id")
    private String conversation_id;

    @ApiModelProperty("消息内容")
    private String query;

    @ApiModelProperty("输出模式。streaming 流式模式，blocking 阻塞模式")
    private String response_mode;

    private T inputs;

    @ApiModelProperty("文件列表")
    private List<FileInfoDto> files;

}
