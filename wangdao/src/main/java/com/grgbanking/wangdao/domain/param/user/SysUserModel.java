package com.grgbanking.wangdao.domain.param.user;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.grgbanking.wangdao.domain.model.MenuDO;
import com.wuwenze.poi.annotation.Excel;
import com.wuwenze.poi.annotation.ExcelField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
@Data
@ApiModel("根据id查询系统用户信息出参模型")
@Excel("用户数据")
public class SysUserModel implements Serializable {

    @ApiModelProperty(value = "用户ID")
    private Long id;

    @ApiModelProperty(value = "用户账号")
    private String username;

    @ApiModelProperty(value = "密码")
    private String password;

    @ApiModelProperty(value = "用户昵称")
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

    @ApiModelProperty(value = "用户邮箱")
    private String email;

    @ApiModelProperty(value = "手机号码")
    private String phone;

    @ApiModelProperty(value = "用户等级")
    private Short hierarchy;

    @ApiModelProperty(value = "用户来源：1-电脑 2-微信")
    private Integer dataSource;

    @ApiModelProperty(value = "数据标识")
    private String dataIdentify;

    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @ExcelField(value = "备注")
    @ApiModelProperty("备注")
    private String remark;

    @ExcelField(value = "模型权限")
    @ApiModelProperty("模型权限")
    private String modelAuth;
}
