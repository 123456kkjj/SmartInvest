package com.grgbanking.wangdao.domain.param.write.sentence;

import com.alibaba.excel.annotation.ExcelProperty;
import com.wuwenze.poi.annotation.Excel;
import com.wuwenze.poi.annotation.ExcelField;
import lombok.Data;

/**
 * @author huangliwen
 * @date 2025/6/4 14:34
 * @description: 金句导入dto
 */
@Data
@Excel("金句导入")
public class WriteSentenceExcelDTO {

    // 多个标签英文逗号分隔，每个为 一级-二级
    @ExcelField("标签")
    @ExcelProperty("标签")
    private String tags;

    @ExcelField("金句内容")
    @ExcelProperty("金句内容")
    private String sentenceContent;

    @ExcelField("领导人")
    @ExcelProperty("领导人")
    private String leaderName;

    @ExcelField("金句场景")
    @ExcelProperty("金句场景")
    private String sentenceScene;


}
