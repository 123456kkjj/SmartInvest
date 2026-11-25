package com.grgbanking.wangdao.wudao.entity.dto;

import cn.hutool.core.annotation.Alias;
import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @company 广州广电运通智能科技有限公司
 * @ClassName ArticleInfoDto
 * @Description
 * @Author xiaoma
 * @Date 2025/5/8 17:27
 * @Version 1.0
 */

@Data
@ApiModel("文章信息Dto")
@AllArgsConstructor
@NoArgsConstructor
public class ArticleInfoDto {

    @ApiModelProperty("内容")
    private String content;

    @ApiModelProperty("创建时间")
    @Alias("created_at")
    private String createTime;

    @ApiModelProperty("创建人")
    @Alias("created_by")
    private String createdBy;

    @ApiModelProperty("数据集ID")
    @Alias("dataset_id")
    private String datasetId;

    @ApiModelProperty("数据集名称")
    @Alias("dataset_name")
    private String datasetName;

    @ApiModelProperty("文档ID")
    @Alias("document_id")
    private String documentId;

    @ApiModelProperty("文档名称")
    @Alias("document_name")
    private String documentName;

    @ApiModelProperty("文档URL")
    @Alias("document_url")
    private String documentUrl;

    @ApiModelProperty("高亮的段落下标")
    private List<List<Integer>> duplicateSpansList;

    @ApiModelProperty("分数")
    private Double score;

    @ApiModelProperty("段落ID")
    @Alias("segment_id")
    private String segmentId;

    @ApiModelProperty("更新时间")
    @Alias("updated_at")
    private String updateTime;

    @ApiModelProperty("更新人")
    @Alias("updated_by")
    private String updatedBy;

    /**
     * 全文高亮起止坐标
     */
    @ApiModelProperty("全文高亮起止坐标")
    private List<Integer> documentLocation;
}
