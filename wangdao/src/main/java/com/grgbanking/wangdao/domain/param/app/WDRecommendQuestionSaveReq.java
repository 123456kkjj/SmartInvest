package com.grgbanking.wangdao.domain.param.app;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author futikang
 * @version 1.0
 * @date 2025-06-06
 * @description 悟道推荐问题保存
 */
@Data
public class WDRecommendQuestionSaveReq {

    @ApiModelProperty("configId")
    private Long configId;

    @ApiModelProperty("自定义推荐问题")
    private List<String> recommendQuestionList;

}
