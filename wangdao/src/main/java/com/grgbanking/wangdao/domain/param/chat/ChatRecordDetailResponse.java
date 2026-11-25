package com.grgbanking.wangdao.domain.param.chat;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@ApiModel("问答历史记录详情")
@Data
public class ChatRecordDetailResponse {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("应用主键（助手/模型）")
    private Long modelId;

    @ApiModelProperty("记录类型 0-助手 1-模型")
    private Integer type;

    @ApiModelProperty("用户主键")
    private Long userId;

    @ApiModelProperty("问答流水号")
    private String chatNo;

    @ApiModelProperty("问题")
    private String question;

    @ApiModelProperty("回答")
    private String answer;

    @ApiModelProperty("是否第一个问题")
    private Boolean first;

    @ApiModelProperty("是否展示，1是，0否")
    private Boolean show;

    @ApiModelProperty("回答次数，默认1")
    private Long answerCount;

    @ApiModelProperty("反馈结果：true点赞，false点踩")
    private Boolean feedbackResult;

    @ApiModelProperty("反馈内容，点踩时使用")
    private String feedbackContent;

    @ApiModelProperty("是否深度搜索")
    private boolean deepSearchFlag;

    @ApiModelProperty("是否网络搜索")
    private boolean webSearchFlag;

    @ApiModelProperty("网络搜索结果")
    private JSONArray webContentJson;

    @ApiModelProperty("是否文件上传")
    private boolean fileUploadFlag;

    @ApiModelProperty("文件信息")
    private JSONArray fileInfoJson;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("创建人主键")
    @TableField(fill = FieldFill.INSERT)
    Long createId;

    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    LocalDateTime createTime;

    @ApiModelProperty("更新人主键")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    Long updateId;

    @ApiModelProperty("更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    LocalDateTime updateTime;

    public void setWebContentJson(String webContent) {
        if (webContent != null) {
            try {
                this.webContentJson = JSON.parseArray(webContent);
            } catch (Exception e) {

            }
        }
    }

    public void setFileInfoJson(String fileInfo) {
        if (fileInfo != null) {
            try {
                this.fileInfoJson = JSON.parseArray(fileInfo);
            } catch (Exception e) {
            }
        }
    }
}
