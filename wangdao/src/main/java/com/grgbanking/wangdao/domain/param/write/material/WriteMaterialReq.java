package com.grgbanking.wangdao.domain.param.write.material;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author lin
 * @date 2025-06-13
 */
@Data
@ApiModel(value = "素材库请求VO", description = "素材库请求VO")
public class WriteMaterialReq {

    /**
     * 上级id(-1为根目录)
     */
    @ApiModelProperty(value = "上级id(-1为根目录)", name = "parentId")
    private Long parentId;


    /**
     * 文件名称
     */
    @ApiModelProperty(value = "文件名称", name = "fileName")
    private String fileName;


    /**
     * 标签名称
     */
    @ApiModelProperty(value = "标签", name = "labelName")
    private String labelName;

}
