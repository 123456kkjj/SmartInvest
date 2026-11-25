package com.grgbanking.wangdao.domain.param.write.sentence;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author huangliwen
 * @date 2025/6/3 13:36
 * @description: 金句添加请求参数
 */

@ApiModel("金句添加请求参数")
@Data
public class WriteSentenceAddRequest {


    @ApiModelProperty(value = "标签列表(二级分类id)",required = true)
    @NotEmpty(message = "标签列表不能为空")
    private List<Long> subClassificationIds;


    @ApiModelProperty("金句场景")
    @Length(max = 255 , message = "金句场景长度不能超过255个字符")
    private String sentenceScene;


    @ApiModelProperty("领导人")
    @Length(max = 50, message = "领导人长度不能超过50个字符")
    private String leaderName;


    @ApiModelProperty(value = "金句内容",required = true)
    @NotEmpty(message = "金句内容不能为空")
    @Length(max = 100, message = "金句内容长度不能超过100个字符")
    private String sentenceContent;






}
