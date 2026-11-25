package com.grgbanking.wangdao.domain.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.google.common.base.Joiner;
import com.google.common.collect.Sets;
import com.grgbanking.wangdao.base.entity.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Data
@TableName("write_proofread")
@EqualsAndHashCode(callSuper = true)
public class WriteProofread extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "校对项名称")
    private String name;

    @ApiModelProperty(value = "校对项类型 0-常规 1-敏感")
    private Integer type;

    @ApiModelProperty(value = "关键词，多个用,分割")
    private String keywords;

    public Set<String> getKeyword_list(){
        Set<String> set = Sets.newHashSet();
        if (Objects.nonNull(keywords)) {
            set = Arrays.asList(keywords.split(",")).stream().map(String::trim).collect(Collectors.toSet());
        }
        return set;
    }

    public void setKeyword_list(Set<String> keyword_list){
        if (CollectionUtils.isNotEmpty(keyword_list)) {
            keywords = Joiner.on(",").join(keyword_list);
        }
    }
}
