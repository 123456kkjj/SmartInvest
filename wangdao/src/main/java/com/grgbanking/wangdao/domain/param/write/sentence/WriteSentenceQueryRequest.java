package com.grgbanking.wangdao.domain.param.write.sentence;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.grgbanking.wangdao.base.entity.PageQueryModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author huangliwen
 * @date 2025/6/3 9:52
 * @description: 金句库查询请求参数
 */

@ApiModel(value = "金句库查询请求参数")
@Data
public class WriteSentenceQueryRequest extends PageQueryModel {

    @ApiModelProperty(value = "二级分类ID")
    private Long subClassificationId;

    @ApiModelProperty(value = "关键字搜索")
    private String keyword;


    @ApiModelProperty(value = "用户id")
    @JsonIgnore
    private Long userId;

    @ApiModelProperty(value = "是否查询已收藏")
    @JsonIgnore
    private Boolean isOnlyFavor;

    @ApiModelProperty(value = "一级分类id")
    private Long classificationId;




}
