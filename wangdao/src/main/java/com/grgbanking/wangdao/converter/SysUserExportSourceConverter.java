package com.grgbanking.wangdao.converter;

import com.grgbanking.wangdao.base.constant.UserDataSourceConstant;
import com.wuwenze.poi.convert.WriteConverter;
import com.wuwenze.poi.exception.ExcelKitReadConverterException;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;

/**
 * @Description TODO
 * @Author ranyao
 * @Date 2023-11-16 13:21
 */
@Slf4j
public class SysUserExportSourceConverter implements WriteConverter {
    @Override
    public String convert(Object o) throws ExcelKitReadConverterException {
        Integer dateValue = null;
        try {
            dateValue = Integer.valueOf(o.toString());
        } catch (Exception e) {
            log.error("数据来源{}直接转换Integer失败", o);
        }
        String value = "";
        if (Objects.isNull(dateValue)) {
            return value;
        }

        try {
            value = UserDataSourceConstant.valueOf(dateValue).getName();
        } catch (Exception e) {
            log.error("数据来源转换失败：{}", o);
            throw new ExcelKitReadConverterException("性别转换失败");
        }

        return value;
    }
}
