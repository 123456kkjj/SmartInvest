package com.grgbanking.wangdao.domain.param.app;

import com.grgbanking.wangdao.base.annotation.EnumValue;
import com.grgbanking.wangdao.base.constant.WDRecommendQuestionTypeConstant;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@ApiModel("推荐问题保存请求")
public class RecommendQuestionSaveReq {

    @ApiModelProperty(value = "配置ID", required = true)
    @NotNull(message = "配置id不能为空")
    private Long configId;

    @ApiModelProperty("是否启用推荐问题")
    private boolean recommendQuestionFlag;

    @ApiModelProperty("推荐问配置方式（1-调用悟道 2-本地配置 3-调用服务）")
    @EnumValue(enumClass = WDRecommendQuestionTypeConstant.class, keyColumn = "code")
    private Integer recommendQuestionType;

    @ApiModelProperty("推荐问题服务地址（配置方式为3时使用）")
    private String recommendQuestionUrl;

    @ApiModelProperty("自定义推荐问题")
    private List<String> recommendQuestionList;

}
