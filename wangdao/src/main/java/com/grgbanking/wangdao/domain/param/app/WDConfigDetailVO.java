package com.grgbanking.wangdao.domain.param.app;

import com.grgbanking.wangdao.domain.model.AppWdConfig;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel("悟道配置详情")
public class WDConfigDetailVO extends AppWdConfig {

    @ApiModelProperty("自定义推荐问题")
    private List<String> recommendQuestionList;
}
