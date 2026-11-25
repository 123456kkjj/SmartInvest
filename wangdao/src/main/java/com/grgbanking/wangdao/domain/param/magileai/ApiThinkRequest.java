package com.grgbanking.wangdao.domain.param.magileai;

import com.alibaba.fastjson2.JSONArray;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @Description 算法模型参数
 * @Author ranyao
 * @Date 2023-06-27 8:50
 */
@Data
@ApiModel("联想模型参数")
@NoArgsConstructor
@AllArgsConstructor
public class ApiThinkRequest {

    @ApiModelProperty("请求ID")
    private String uid;

    @ApiModelProperty("模型编码")
    private String model_code;

    @ApiModelProperty("问题")
    private String query;

    @ApiModelProperty("网页内容")
    private JSONArray web_content = new JSONArray();

    @ApiModelProperty("文件内容")
    private JSONArray doc_content = new JSONArray();

    @ApiModelProperty(value = "对话历史")
    private List<ApiThinkHistory> history;

}
