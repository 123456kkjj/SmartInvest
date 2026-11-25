package com.grgbanking.wangdao.converter;

import com.wuwenze.poi.convert.ReadConverter;
import com.wuwenze.poi.convert.WriteConverter;
import com.wuwenze.poi.exception.ExcelKitReadConverterException;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.DateUtil;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Objects;

/**
 * @Description TODO
 * @Author ranyao
 * @Date 2023-11-16 13:21
 */
@Slf4j
public class SysUserExportDateConverter implements WriteConverter {
    @Override
    public String convert(Object o) throws ExcelKitReadConverterException {
        LocalDateTime dateValue = null;
        try {
            dateValue = (LocalDateTime) o;
        } catch (Exception e) {
            log.error("{}直接转换日期失败", o);
        }
        String value = "";
        if (Objects.isNull(dateValue)) {
            return value;
        }


        try {
            value = dateValue.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        } catch (Exception e) {
            log.error("表格数值{}转换日期失败", o);
            throw new ExcelKitReadConverterException("时间格式解析失败 [yyyy-MM-dd HH:mm:ss]");
        }
        return value;
    }
}
