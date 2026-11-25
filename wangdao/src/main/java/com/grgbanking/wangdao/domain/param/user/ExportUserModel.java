package com.grgbanking.wangdao.domain.param.user;

import com.wuwenze.poi.annotation.Excel;
import com.wuwenze.poi.annotation.ExcelField;
import lombok.Data;

/**
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
@Data
@Excel(value = "系统用户")
public class ExportUserModel {

    @ExcelField(value = "用户账号")
    private String username;

    @ExcelField(value = "用户昵称")
    private String nickName;

    @ExcelField(value = "所属部门")
    private String dept;

    @ExcelField(value = "职位")
    private String job;

    @ExcelField(value = "性别")
    private String sexLabel;

    @ExcelField(value = "手机号码")
    private String phone;

    @ExcelField(value = "用户来源")
    private String dataSourceLabel;

    @ExcelField(value = "模型权限")
    private String modelAuth;

    @ExcelField(value = "创建时间")
    private String createTimeStr;

    @ExcelField(value = "备注")
    private String remark;


}
