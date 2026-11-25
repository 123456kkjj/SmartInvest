package com.grgbanking.wangdao.controller.sys;

import com.grgbanking.wangdao.base.constant.FileParserContentTypeEnum;
import com.grgbanking.wangdao.base.constant.FileParserTaskTypeEnum;
import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.domain.param.file.FileTransferStartRequest;
import com.grgbanking.wangdao.domain.param.file.FileTransferStopRequest;
import com.grgbanking.wangdao.domain.param.file.FileUploadResult;
import com.grgbanking.wangdao.domain.param.write.parser.FileParserResultDTO;
import com.grgbanking.wangdao.service.system.ISysFileParserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE;

/**
 * @author ryan
 */
@Slf4j
@RestController
@Api(tags = "管理 - 文件识别")
@RequestMapping("/manage/sys/file-parser")
public class SysFileParserController {

    @Resource
    private ISysFileParserService baseService;

    @ApiOperation(value = "开始文件识别", consumes = MULTIPART_FORM_DATA_VALUE, produces = APPLICATION_JSON_VALUE)
    @PostMapping("/start")
    public R<FileUploadResult> parserStart(@Validated FileTransferStartRequest request) {
        return R.ok(baseService.runAsyncGet(request.getTaskId(), request.getFile(), FileParserContentTypeEnum.MD_CONTENT));

    }

    @ApiOperation(value = "终止文件识别",  produces = APPLICATION_JSON_VALUE)
    @PostMapping("/stop")
    public R<FileUploadResult> parserStop(@Validated @RequestBody FileTransferStopRequest request) {
        baseService.asyncStop(request.getTaskId(), FileParserTaskTypeEnum.COMMON, request.getFileId());
        return R.ok();
    }

    @ApiOperation(value = "预览文件")
    @GetMapping("/preview/{fileId}")
    public R<FileParserResultDTO> preview(@PathVariable Long fileId) {
        return R.ok(baseService.preview(fileId));
    }

}