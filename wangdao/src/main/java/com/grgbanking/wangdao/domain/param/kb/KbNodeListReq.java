package com.grgbanking.wangdao.domain.param.kb;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author wuzefan
 * @date 2026-09-08
 */
@Data
@ApiModel(value = "KbNodeListReq", description = "知识库列表查询参数")
public class KbNodeListReq {

    @ApiModelProperty(value = "父文件夹id,顶级父ID为-1", required = true)
    @NotNull(message = "parentId不能为空")
    private Long parentId;

    @ApiModelProperty(value = "文件名称（模糊查询）")
    private String fileName;
}
