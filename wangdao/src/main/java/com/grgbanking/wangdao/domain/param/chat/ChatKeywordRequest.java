package com.grgbanking.wangdao.domain.param.chat;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @Description 问答参数
 * @Author ranyao
 * @Date 2023-06-27 8:50
 */
@Data
@ApiModel("关键词参数")
public class ChatKeywordRequest {
    /**
     * 助手主键
     */
    @NotNull(message="[助手主键]不能为空")
    @ApiModelProperty(value = "助手主键 modelType=3/4的助手可用，其他类型助手无法使用", required = true)
    private Long modelId;
    /**
     * 问题
     */
    @NotBlank(message="[关键词]不能为空")
    @ApiModelProperty(value = "关键词", required = true)
    private String keyword;
    /**
     * 请求类型
     */
    @ApiModelProperty(value = "请求类型，1：问数据，2：问知识")
    private String reqType;
    /**
     * 请求类型
     */
    @ApiModelProperty(value = "领域类型")
    private String department;
    /**
     * 操作类型
     */
    @ApiModelProperty(value = "0：模糊查找 1：精确查找")
    private Integer type = 0;

    @ApiModelProperty("领域列表")
    private List<String> domainList;
}
