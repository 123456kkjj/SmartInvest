package com.grgbanking.wangdao.domain.param.usage;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.grgbanking.wangdao.base.entity.PageQueryModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author ryan
 * @version 1.0
 * @time 2023/10/8
 */
@Data
@ApiModel("意见反馈分页查询入参模型")
public class PageQueryUsageFeedback extends PageQueryModel implements Serializable {

    @ApiModelProperty("反馈类型 1-故障 2-建议 3-投诉")
    private Integer dataType;

    @ApiModelProperty("反馈来源 1-pc 2-微信")
    private Integer dataSource;

    @ApiModelProperty("联系方式")
    private String contactWay;

    @ApiModelProperty("处理结果 0-未处理 1-已处理")
    private Integer handleResult;

    @ApiModelProperty("提交用户")
    private String createUser;
}
