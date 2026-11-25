package com.grgbanking.wangdao.wudao.entity.vo.req;

import com.grgbanking.wangdao.wudao.entity.dto.FileInfoDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @company 广州广电运通智能科技有限公司
 * @ClassName ChatReq
 * @Description
 * @Author xiaoma
 * @Date 2025/4/30 14:16
 * @Version 1.0
 */

@Data
@ApiModel("聊天请求参数")
public class ChatReq {

    @ApiModelProperty(value = "用户id", required = true)
    @NotBlank(message = "用户id不能为空")
    private String userId;

    @ApiModelProperty("会话id（不传则为新会话）")
    private String conversationId;

    @ApiModelProperty(value = "提问内容", required = true)
    @NotBlank(message = "提问内容不能为空")
    private String query;

    @ApiModelProperty("应用id")
    private String appId;

    @ApiModelProperty("文件列表")
    private List<FileInfoDto> files;
}
