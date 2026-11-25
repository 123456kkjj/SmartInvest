package com.grgbanking.wangdao.domain.param.user;

import com.grgbanking.wangdao.base.entity.PageQueryModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("系统用户分页查询入参模型")
public class PageQuerySysUser extends PageQueryModel implements Serializable {

    @ApiModelProperty("账号")
    private String username;

    @ApiModelProperty("用户名")
    private String nickName;

    @ApiModelProperty(value = "工号")
    private String workNum;

    @ApiModelProperty(value = "所属部门")
    private String dept;

    @ApiModelProperty("手机号码")
    private String phone;

    @ApiModelProperty(value = "用户来源：1-电脑 2-微信")
    private Integer dataSource;

    @ApiModelProperty(value = "模型ID列表")
    private List<Long> modelIdList;
}
