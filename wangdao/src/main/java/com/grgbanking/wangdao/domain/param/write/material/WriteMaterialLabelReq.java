package com.grgbanking.wangdao.domain.param.write.material;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author lin
 * @date 2025-06-17
 */
@Data
@ApiModel(value = "素材库标签修改VO", description = "素材库标签修改VO")
public class WriteMaterialLabelReq {
    @ApiModelProperty(value = "素材库id", name = "materialId")
    private Long materialId;

    @ApiModelProperty(value = "标签id", name = "labelNames")
    private List<String> labelNames;
}
