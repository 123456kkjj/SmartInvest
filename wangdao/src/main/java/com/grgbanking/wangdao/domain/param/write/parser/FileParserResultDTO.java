package com.grgbanking.wangdao.domain.param.write.parser;

import com.alibaba.fastjson2.JSONArray;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("写作 - 文件解析结果 - 内容")
public class FileParserResultDTO {

    /**
     *  RUNNING(0, "解析中"),
     *  SUCCESS(1, "成功"),
     *  FAILED(2, "失败"),
     *  CANCEL(3, "取消")
     */
    private Integer parserStatus;

    private Long fileId;

    private String fileName;

    private String md_content;

    private String html_content;

    private JSONArray detail_info;
}
