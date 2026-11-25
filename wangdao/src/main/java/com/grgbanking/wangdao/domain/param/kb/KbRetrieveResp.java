package com.grgbanking.wangdao.domain.param.kb;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author wuzefan
 * @date 2026-09-08
 */
@Data
@ApiModel(value = "KbRetrieveResp", description = "知识库检索结果")
public class KbRetrieveResp {

    @ApiModelProperty("检索记录")
    private List<KbRetrieveRecord> records;

    @Data
    @ApiModel(value = "KbRetrieveRecord", description = "检索记录")
    public static class KbRetrieveRecord {

        @ApiModelProperty("分段内容")
        private String content;

        @ApiModelProperty("相关性得分")
        private Double score;

        @ApiModelProperty("来源节点id")
        private Long nodeId;

        @ApiModelProperty("来源文件id（可用于预览）")
        private Long fileId;

        @ApiModelProperty("来源文件名称")
        private String fileName;
    }
}