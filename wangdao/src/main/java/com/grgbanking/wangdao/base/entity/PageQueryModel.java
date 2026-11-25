package com.grgbanking.wangdao.base.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
@Data
@ApiModel(value = "PageQueryModel", description = "分页查询基础参数")
public class PageQueryModel implements Serializable {

    @ApiModelProperty("页码")
    private Integer pageNo = 1;

    @ApiModelProperty("页面大小")
    private Integer pageSize = 10;

    @ApiModelProperty("开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime startTime;

    @ApiModelProperty("结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime endTime;
}
