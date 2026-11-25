package com.grgbanking.wangdao.domain.param.magileai;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description 算法模型参数
 * @Author ranyao
 * @Date 2023-06-27 8:50
 */
@Data
@ApiModel("银行智能助手关键词参数")
@NoArgsConstructor
@AllArgsConstructor
public class ApiBankKeywordRequest {

    @ApiModelProperty("关键词")
    private String keyword;

}
