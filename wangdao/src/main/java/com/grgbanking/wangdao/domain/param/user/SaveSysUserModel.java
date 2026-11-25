package com.grgbanking.wangdao.domain.param.user;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;

/**
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
@Data
@Accessors(chain = true)
@ApiModel("修改系统用户信息入参模型")
public class SaveSysUserModel implements Serializable {

    @ApiModelProperty(value = "用户账号",required = true)
    @NotEmpty(message = "用户账号不能为空")
    private String username;
    @ApiModelProperty(value = "密码")
    private String password;
    @ApiModelProperty(value = "用户昵称",required = true)
    @NotEmpty(message = "用户昵称不能为空")
    private String nickName;
    @ApiModelProperty(value = "用户头像")
    private String avatar;
    @ApiModelProperty(value = "工号")
    private String workNum;
    @ApiModelProperty(value = "所属部门")
    private String dept;
    @ApiModelProperty(value = "职位")
    private String job;
    @ApiModelProperty(value = "办公地点")
    private String officePlace;
    @ApiModelProperty(value = "用户性别")
    private Short sex;
    @ApiModelProperty(value = "用户邮箱",required = true)
    @NotEmpty(message = "用户邮箱不能为空")
    private String email;
    @ApiModelProperty(value = "手机号码",required = true)
    @NotEmpty(message = "手机号码不能为空")
    private String phone;
    @ApiModelProperty(value = "用户等级")
    private Short hierarchy;
    @ApiModelProperty(value = "备注")
    private String remark;
    @ApiModelProperty(value = "数据来源", notes = "1-电脑 2-微信 3-门户")
    private Integer dataSource;

    private String dataIdentify;

    @ApiModelProperty(value = "租户")
    private Long tenantId;
}
