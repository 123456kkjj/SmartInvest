package com.grgbanking.wangdao.converter;

import com.wuwenze.poi.convert.ReadConverter;
import com.wuwenze.poi.exception.ExcelKitReadConverterException;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.DateUtil;

import java.time.LocalDate;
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
public class ChatLibraryImportDateConverter implements ReadConverter {
    @Override
    public Object convert(Object o) throws ExcelKitReadConverterException {
        String value = o.toString();
        LocalDate dateValue = null;
        try {
            dateValue = LocalDate.parse(value, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        } catch (Exception e) {
            log.error("{}直接转换日期失败", value);
        }

        if (Objects.nonNull(dateValue)) {
            return dateValue;
        }

        try {
            Date javaDate = DateUtil.getJavaDate(Double.parseDouble(value));
            dateValue = javaDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        } catch (Exception e) {
            log.error("表格数值{}转换日期失败", value);
            throw new ExcelKitReadConverterException("时间格式解析失败 [yyyy-MM-dd]");
        }
        return dateValue;
    }
}
