package com.grgbanking.wangdao.domain.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.grgbanking.wangdao.base.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @author lijiheng
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("sys_dict")
public class SysDict extends BaseEntity {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /** 字典编码 */
    private String dictCode;
    /** 字典名称 */
    private String dictName;
    /** 字典项名称 */
    private String itemName;
    /** 字典项值 */
    private String itemValue;
    /** 排序 */
    private Integer orderNum;
    /** 描述 */
    private String remark;
}
