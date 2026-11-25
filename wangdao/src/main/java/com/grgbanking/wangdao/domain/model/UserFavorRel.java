package com.grgbanking.wangdao.domain.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.grgbanking.wangdao.base.entity.BaseEntity;
import lombok.Data;

/**
 * @author huangliwen
 * @date 2025/6/10 13:58
 * @description: 用户收藏关系表
 */

@TableName("user_favor_rel")
@Data
public class UserFavorRel extends BaseEntity {


    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField(value = "user_id")
    private Long userId;

    @TableField(value = "biz_id")
    private Long bizId;

    @TableField(value = "classification_type")
    private Integer classificationType;


}
