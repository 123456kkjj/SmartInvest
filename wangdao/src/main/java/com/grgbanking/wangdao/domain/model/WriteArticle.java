package com.grgbanking.wangdao.domain.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.grgbanking.wangdao.base.entity.BaseEntity;
import lombok.Data;

import java.io.Serializable;

/**
 * @author huangliwen
 * @date 2025/6/5 8:51
 * @description:
 */

@TableName("write_article")
@Data
public class WriteArticle extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("sub_classification_id")
    private Long subClassificationId;

    @TableField("article_title")
    private String articleTitle;

    @TableField("article_content")
    private String articleContent;

}
