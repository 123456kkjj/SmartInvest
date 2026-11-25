package com.grgbanking.wangdao.domain.param.write.sentence;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import java.util.List;

/**
 * @author huangliwen
 * @date 2025/6/12 19:29
 * @description: 灵感金句请求参数
 */

@Data
@ApiModel(value = "灵感金句请求参数")
public class WriteSentenceSearchRequest {

    @ApiModelProperty(value = "原文内容")
    @Length(min = 1, message = "原文内容不能为空")
    private String text;


    @ApiModelProperty(value = "分类二级id")
    private List<Long> subClassificationIds;


    @ApiModelProperty(value = "排除金句id列表")
    private List<Long> excludeSentenceIds;

    @ApiModelProperty(value = "金句内容")
    @Length(min = 1, message = "金句内容不能为空")
    private String sentenceContent;


}
