package com.grgbanking.wangdao.domain.param.write.example;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author huangliwen
 * @date 2025/6/5 10:14
 * @description: 范文库返回VO
 */

@ApiModel("范文库返回VO")
@Data
public class WriteExampleArticleResponse {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("范文标题")
    private String writeTitle;

    @ApiModelProperty("范文内容")
    private String writeContent;

    @ApiModelProperty("一级分类名称")
    private String classificationName;

    @ApiModelProperty("二级分类名称")
    private String subClassificationName;

    @ApiModelProperty("一级分类id")
    private Long classificationId;

    @ApiModelProperty("二级分类id")
    private Long subClassificationId;

    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;

    @ApiModelProperty("是否收藏 (1-已收藏 0-未收藏)")
    private Integer isFavor;

    @ApiModelProperty("收藏时间")
    private LocalDateTime favorTime;


}
