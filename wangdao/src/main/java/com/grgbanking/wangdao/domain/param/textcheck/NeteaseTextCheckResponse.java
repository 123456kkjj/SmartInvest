package com.grgbanking.wangdao.domain.param.textcheck;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
* 文本在线检测响应对象
*/
@NoArgsConstructor
@AllArgsConstructor
@Data
@ApiModel(value = "neteaseTextCheckResponse", description = "文本在线检测响应结果")
public class NeteaseTextCheckResponse {

    @ApiModelProperty("建议动作 0：通过、1：嫌疑、2：不通过")
    private Integer suggestion;

    @ApiModelProperty("消息")
    private String message;

}
