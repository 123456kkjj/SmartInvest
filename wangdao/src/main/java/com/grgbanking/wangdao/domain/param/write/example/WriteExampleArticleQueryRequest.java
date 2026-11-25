package com.grgbanking.wangdao.domain.param.write.example;

import com.grgbanking.wangdao.base.entity.PageQueryModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import net.minidev.json.annotate.JsonIgnore;

/**
 * @author huangliwen
 * @date 2025/6/5 10:03
 * @description: 范文库查询请求参数
 */

@ApiModel("范文库查询请求参数")
@Data
public class WriteExampleArticleQueryRequest extends PageQueryModel {

    @ApiModelProperty("二级分类id")
    private Long subClassificationId;

    @ApiModelProperty("一级分类id")
    private Long classificationId;


    @ApiModelProperty("关键词")
    private String keyword;


    @JsonIgnore
    private Long userId;

    @JsonIgnore
    private boolean isOnlyFavor;




}
