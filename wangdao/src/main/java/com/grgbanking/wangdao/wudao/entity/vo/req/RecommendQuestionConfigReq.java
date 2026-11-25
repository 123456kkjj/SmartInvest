package com.grgbanking.wangdao.wudao.entity.vo.req;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @company 广州广电运通智能科技有限公司
 * @ClassName RecommendQuestionReq
 * @Description
 * @Author xiaoma
 * @Date 2025/5/19 11:11
 * @Version 1.0
 */
@Data
@ApiModel("推荐问题配置请求参数")
public class RecommendQuestionConfigReq {


    @ApiModelProperty(value = "记录id", required = true)
    @NotBlank(message = "记录id不能为空")
    private String id;

    @ApiModelProperty(value = "应用ID", required = true)
    @NotBlank(message = "应用ID不能为空")
    private String appid;

    /**
     * 推荐问配置方式（0-无配置 1-调用悟道 2-本地配置 3-调用服务）
     */
    @ApiModelProperty(value = "推荐问配置方式（0-无配置 1-调用悟道 2-本地配置 3-调用服务）", required = true)
    @NotNull(message = "推荐问配置方式不能为空")
    private Integer recommendQuestionType;


    @ApiModelProperty(value = "本地配置的推荐问列表")
    private List<String> questions;

    @ApiModelProperty(value = "调用服务的服务地址")
    private String serviceUrl;
}
