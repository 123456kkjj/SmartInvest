package com.grgbanking.wangdao.domain.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.grgbanking.wangdao.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@ApiModel("写作文档")
@TableName("write_doc")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class WriteDoc extends BaseEntity implements Serializable {

    /**
    * id
    */
    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty("id")
    private Long id;
    /**
     * 标题
     */
    @ApiModelProperty("标题")
    private String title;
    /**
     * 全文内容
     */
    @ApiModelProperty("全文内容")
    private String content;
    /**
     * 摘要
     */
    @ApiModelProperty("摘要")
    private String summary;
    /**
     * 大纲
     */
    @ApiModelProperty("大纲")
    private String outline;
    /**
     * 场景
     */
    @ApiModelProperty("场景")
    private String scene;
    /**
     * 关键词
     */
    @ApiModelProperty("关键词")
    private String keywords;
    /**
     * 字数
     */
    @ApiModelProperty("字数")
    private Long words;
    /**
     * 状态 1-未就绪,2-已就绪
     */
    @ApiModelProperty("状态 0-未就绪,10-已保存摘要 20-已保存大纲 30-已保存参考文件 100-可用")
    private Integer status;
    /**
     * 来源 1-生成,2-上传
     */
    @ApiModelProperty("来源 1-生成,2-上传(暂不支持上传)")
    private Integer source;
    /**
    * 备注
    */
    @ApiModelProperty("备注")
    private String remark;

    /**
     * 发文背景
     */
    @ApiModelProperty("发文背景")
    private String reason;
    /**
     * 发文事项
     */
    @ApiModelProperty("发文事项")
    private String matter;
    /**
     * 模板ID
     */
    @ApiModelProperty("模板ID")
    private Long templateId;
    /**
     * 参考文档
     */
    @ApiModelProperty("参考文档 格式{type: 1, id: 100}")
    private String reference;

    /**
     * 招标文件文本内容
     */
    @ApiModelProperty("招标文件文本内容")
    private String bidContent;

    /**
     * 投标文件模板文件id(MinIO)
     */
    @ApiModelProperty("投标文件模板文件id(MinIO)")
    private Long bidTemplateId;
}
