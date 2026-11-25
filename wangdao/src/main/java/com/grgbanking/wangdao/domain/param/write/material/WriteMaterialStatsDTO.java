package com.grgbanking.wangdao.domain.param.write.material;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@ApiModel(value = "素材统计DTO", description = "素材统计DTO")
public class WriteMaterialStatsDTO {

    @ApiModelProperty(value = "目录ID")
    private Long id;

    @ApiModelProperty(value = "总数")
    private Integer totalCount;

    @ApiModelProperty(value = "成功数")
    private Integer successCount;

    @ApiModelProperty(value = "成功数")
    private Long totalSize;
}
