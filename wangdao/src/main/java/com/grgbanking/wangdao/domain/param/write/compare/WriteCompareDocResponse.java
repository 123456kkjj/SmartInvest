package com.grgbanking.wangdao.domain.param.write.compare;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @author zting5
 * @description
 * @date 2025/7/1 14:36
 * @since
 */
@Data
@Accessors(chain = true)
@ApiModel("文档对比返回对象")
public class WriteCompareDocResponse {

    @ApiModelProperty("源文档正文")
    private String sourceContent;
    @ApiModelProperty("源文档名称")
    private String sourceFileName;

    @ApiModelProperty("目标文档正文")
    private String targetContent;
    @ApiModelProperty("目标文档名称")
    private String targetFileName;


    @ApiModelProperty("源文档算法返回对比结果")
    private List<AlgoCompareDocResult> sourceText;

    @ApiModelProperty("目标文档算法返回对比结果")
    private List<AlgoCompareDocResult> targetText;

    @Data
    @Accessors(chain = true)
    public static class AlgoCompareDocResult {

        private String text;

        private Integer category;

        private String id;
    }

}