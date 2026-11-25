package com.grgbanking.wangdao.base.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 基础实体类
 *
 * @author zhuokunteng
 */
@Data
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BaseEntity implements Serializable {

    private static final long serialVersionUID = 1217062727700201638L;

    /**
     * 创建人主键
     */
    @TableField(fill = FieldFill.INSERT)
    Long createId;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(fill = FieldFill.INSERT)
    LocalDateTime createTime;

    /**
     * 更新人主键
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    Long updateId;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    LocalDateTime updateTime;

    /**
     * 是否删除 0否 1删除
     */
//    @TableLogic(value = "false", delval = "true")
//    @TableField(fill = FieldFill.INSERT)
//    Boolean deleted;

    /** 备注 */
    /*private String remark;*/
}