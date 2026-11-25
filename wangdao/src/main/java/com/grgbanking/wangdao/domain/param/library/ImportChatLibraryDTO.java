package com.grgbanking.wangdao.domain.param.library;

import com.grgbanking.wangdao.converter.ChatLibraryImportDateConverter;
import com.wuwenze.poi.annotation.Excel;
import com.wuwenze.poi.annotation.ExcelField;
import lombok.Data;

import java.time.LocalDate;

@Excel("问答知识库导入数据")
@Data
public class ImportChatLibraryDTO {

    @ExcelField(value = "所属库", required = true, maxLength = 50, comment = "提示：必填，长度不能超过50个字符")
    private String dataFrom;

    @ExcelField(value = "所属类别", required = true, maxLength = 50, comment = "提示：必填，长度不能超过50个字符")
    private String dataCategory;

    @ExcelField(value = "文件名", required = true, maxLength = 100, comment = "提示：必填，长度不能超过100个字符")
    private String fileName;

    @ExcelField(value = "文件地址", required = true, maxLength = 1000, comment = "提示：必填，长度不能超过1000个字符")
    private String fileUrl;

    @ExcelField(value = "发布单位", required = true, maxLength = 200, comment = "提示：长度不能超过200个字符")
    private String publishOrg;

    @ExcelField(value = "发布日期", required = true, comment = "格式：yyyy-MM-dd", readConverter = ChatLibraryImportDateConverter.class)
    private LocalDate publishDate;
}
