package com.grgbanking.wangdao.domain.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;

import com.grgbanking.wangdao.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 文档对比
 * @TableName write_doc_compare
 */
@ApiModel("文档对比")
@TableName(value ="write_doc_compare")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class WriteDocCompare extends BaseEntity implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 标题
     */
    private String title;

    /**
     * 源文档id
     */
    private Long sourceId;

    /**
     * 文档分类 1-我的文档 2-素材库 3-范文库 4-本地上传
     */
    private Integer sourceType;

    /**
     * 目标文档id
     */
    private Long targetId;

    /**
     * 文档分类 1-我的文档 2-素材库 3-范文库 4-本地上传
     */
    private Integer targetType;

    /**
     * 大纲
     */
    private String algoResult;

}