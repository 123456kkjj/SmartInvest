package com.grgbanking.wangdao.domain.param.kb;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author wuzefan
 * @date 2026-09-08
 */
@Data
@ApiModel(value = "KbRetrieveReq", description = "知识库检索参数")
public class KbRetrieveReq {

    @ApiModelProperty(value = "检索文本", required = true)
    @NotBlank(message = "检索文本不能为空")
    private String query;

    @ApiModelProperty(value = "选定的节点id（文件夹或文件）", required = true)
    @NotEmpty(message = "选定节点不能为空")
    private List<Long> nodeIds;

    @ApiModelProperty(value = "返回最大结果数，默认5")
    private Integer topK;
}