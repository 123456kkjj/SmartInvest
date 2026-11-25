package com.grgbanking.wangdao.domain.param.user;

import com.wuwenze.poi.annotation.Excel;
import com.wuwenze.poi.annotation.ExcelField;
import lombok.Data;

/**
 * @author huangliwen
 * @date 2025/7/25 14:19
 * @description:
 */
@Data
@Excel("用户信息")
public class UserImportExcelDTO {

    @ExcelField(value = "用户账号")
    private String username;

    @ExcelField(value = "用户昵称")
    private String nickName;

    @ExcelField(value = "所属部门")
    private String dept;

    @ExcelField(value = "手机号码")
    private String phone;

}
