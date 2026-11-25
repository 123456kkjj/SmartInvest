package com.grgbanking.wangdao.domain.param.model;

import com.grgbanking.wangdao.base.entity.PageQueryModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
@Data
@ApiModel("问答应用分页查询入参模型")
public class PageQueryChatModel extends PageQueryModel implements Serializable {
    @ApiModelProperty("应用名称")
    private String modelName;

    @ApiModelProperty("应用类型")
    private Integer modelType;

    @ApiModelProperty("角色ID列表")
    private List<Long> roleIdList;
}
