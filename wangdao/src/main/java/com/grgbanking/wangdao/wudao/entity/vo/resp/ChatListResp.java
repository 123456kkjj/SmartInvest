package com.grgbanking.wangdao.wudao.entity.vo.resp;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.Date;

/**
 * @company 广州广电运通智能科技有限公司
 * @ClassName ChatListReq
 * @Description
 * @Author xiaoma
 * @Date 2025/4/30 15:37
 * @Version 1.0
 */

@Data
@ApiModel("会话列表请求参数")
public class ChatListResp {

    @ApiModelProperty("数据库记录id")
    private String id;

    @ApiModelProperty("用户id")
    @NotBlank(message = "用户id不能为空")
    private String conversationId; // 用户id

    @ApiModelProperty("会话名称")
    private String name;

    @ApiModelProperty("会话创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @ApiModelProperty("会话更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
}
