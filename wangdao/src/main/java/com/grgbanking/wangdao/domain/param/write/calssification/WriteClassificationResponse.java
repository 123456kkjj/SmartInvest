package com.grgbanking.wangdao.domain.param.write.calssification;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author huangliwen
 * @date 2025/6/3 13:57
 * @description: 分类响应VO
 */

@ApiModel(value = "分类响应VO")
@Data
public class WriteClassificationResponse {

    @ApiModelProperty(value = "一级分类ID")
    private Long classificationId;


    @ApiModelProperty(value = "一级分类名称")
    private String classificationName;

    @ApiModelProperty(value = "二级分类ID")
    private Long subClassificationId;

    @ApiModelProperty(value = "二级分类名称")
    private String subClassificationName;

    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createTime;

}
