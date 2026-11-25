package com.grgbanking.wangdao.wudao.entity.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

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
@ApiModel("会话详情参数")
public class ChatDetailDto {


    @ApiModelProperty("提问内容")
    private String question;

    @ApiModelProperty("回答内容")
    private String answer;

    @ApiModelProperty("会话创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @ApiModelProperty("会话更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    @ApiModelProperty("内容")
    private String content;

    @ApiModelProperty("文档名称")
    private String documentName;

    @ApiModelProperty("文档URL")
    private String documentUrl;

    @ApiModelProperty("高亮的段落下标")
    private String duplicateSpans;
}
