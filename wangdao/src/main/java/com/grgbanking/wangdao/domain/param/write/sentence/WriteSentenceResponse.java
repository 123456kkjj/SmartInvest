package com.grgbanking.wangdao.domain.param.write.sentence;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import net.minidev.json.annotate.JsonIgnore;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author huangliwen
 * @date 2025/6/3 9:53
 * @description:
 */

@ApiModel(value = "金句库-响应VO")
@Data
public class WriteSentenceResponse {


    @ApiModelProperty(value = "金句ID")
    private Long id;

    @ApiModelProperty(value = "金句内容")
    private String sentenceContent;

    @ApiModelProperty(value = "金句场景")
    private String sentenceScene;

    @ApiModelProperty(value = "金句标签列表")
    private List<String> sentenceClassificationList;

    @ApiModelProperty(value = "金句标签id列表")
    private List<Long> sentenceClassificationIdList;


    @ApiModelProperty(value = "领导人")
    private String leaderName;

    @ApiModelProperty(value = "是否收藏（0：未收藏，1：已收藏）")
    private Integer isFavor;

    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createTime;

    @ApiModelProperty(value = "收藏时间")
    private LocalDateTime favorTime;


    @JsonIgnore
    private String sentenceClassificationNames;

    @JsonIgnore
    private String sentenceClassificationIds;


    public void setSentenceClassificationIds(String sentenceClassificationIds) {
        this.sentenceClassificationIds = sentenceClassificationIds;
        if(StrUtil.isNotEmpty(sentenceClassificationIds)){
            List<String> split = StrUtil.split(sentenceClassificationIds, StrUtil.C_COMMA);
            this.sentenceClassificationIdList = Convert.toList(Long.class, split);
        }
    }

    public void setSentenceClassificationNames(String sentenceClassificationNames) {
        this.sentenceClassificationNames = sentenceClassificationNames;
        if(StrUtil.isNotEmpty(sentenceClassificationNames)){
            this.sentenceClassificationList = StrUtil.split(sentenceClassificationNames, StrUtil.C_COMMA);
        }
    }

}
