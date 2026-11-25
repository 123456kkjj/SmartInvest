package com.grgbanking.wangdao.domain.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.grgbanking.wangdao.base.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * @author huangliwen
 * @date 2025/6/3 9:47
 * @description: 金句表实体类
 */

@TableName("write_sentence")
@Data
@EqualsAndHashCode(callSuper = true)
public class WriteSentence extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("sentence_content")
    private String sentenceContent;

    @TableField("sentence_scene")
    private String sentenceScene;

    @TableField("leader_name")
    private String leaderName;



}
