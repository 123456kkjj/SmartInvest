package com.grgbanking.wangdao.wudao.entity.vo.req;

import cn.hutool.core.annotation.Alias;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @company 广州广电运通智能科技有限公司
 * @ClassName ServiceRecommendQuestionReq
 * @Description
 * @Author xiaoma
 * @Date 2025/5/22 10:08
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ServiceRecommendQuestionReq {

    @ApiModelProperty("问题")
    private String question;

    @ApiModelProperty("地址")
    private String url;

    @ApiModelProperty("知识库名称")
    @Alias("knowledge_name")
    private String knowledgeName;
}
