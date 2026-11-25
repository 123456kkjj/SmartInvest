package com.grgbanking.wangdao.domain.param.kb;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author wuzefan
 * @date 2026-09-08
 */
@Data
@ApiModel(value = "KbNodeResp", description = "知识库节点查询结果")
public class KbNodeResp {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("上级id")
    private Long parentId;

    @ApiModelProperty("文件/文件夹名称")
    private String nodeName;

    @ApiModelProperty("节点类型（1:文件夹,2:文件）")
    private Integer nodeType;

    @ApiModelProperty("文件id")
    private Long fileId;

    @ApiModelProperty("文件大小（文件夹为汇总大小）")
    private Long nodeSize;

    @ApiModelProperty("索引状态（0:排队中 1:解析中 2:已完成 3:失败）")
    private Integer indexStatus;

    @ApiModelProperty("索引状态文本")
    private String indexStatusText;

    @ApiModelProperty("已索引分段数")
    private Integer completedSegments;

    @ApiModelProperty("分段总数")
    private Integer totalSegments;

    @ApiModelProperty("文件夹下已完成文件数")
    private Integer completedCount;

    @ApiModelProperty("文件夹下文件总数")
    private Integer totalCount;

    @ApiModelProperty("失败原因")
    private String errorMsg;

    @ApiModelProperty("创建人")
    private String username;

    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;
}