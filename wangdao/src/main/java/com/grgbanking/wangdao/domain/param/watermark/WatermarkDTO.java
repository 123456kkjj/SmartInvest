package com.grgbanking.wangdao.domain.param.watermark;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 水印配置
 *
 * @author ljh
 * @date 2022-10-11 13:51
 */
@Data
public class WatermarkDTO {

    @ApiModelProperty("水印类型 0-不使用水印 1-系统默认(用户名) 2-文字水印")
    private Integer type;

    @ApiModelProperty("文字内容")
    private String text;

    @ApiModelProperty("字号")
    private Integer fontSize;

    @ApiModelProperty("颜色")
    private String color;

    @ApiModelProperty("透明度")
    private Float opacity;

}
