package com.grgbanking.wangdao.controller.chat;

import com.alibaba.fastjson2.JSONObject;
import com.grgbanking.wangdao.base.constant.FileParserContentTypeEnum;
import com.grgbanking.wangdao.base.constant.FileParserTaskTypeEnum;
import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.domain.param.chat.ChatKeywordRequest;
import com.grgbanking.wangdao.domain.param.chat.ChatQuestionRequest;
import com.grgbanking.wangdao.domain.param.chat.ChatQuestionResponse;
import com.grgbanking.wangdao.domain.param.file.FileTransferStartRequest;
import com.grgbanking.wangdao.domain.param.file.FileTransferStopRequest;
import com.grgbanking.wangdao.domain.param.file.FileUploadResult;
import com.grgbanking.wangdao.service.chat.IChatQAService;
import com.grgbanking.wangdao.service.system.ISysFileParserService;
import com.grgbanking.wangdao.utils.HttpEventStream;
import com.grgbanking.wangdao.utils.HttpSendMessageUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE;

/**
 * @author ryan
 */
@Slf4j
@RestController
@Api(tags = "聊天 - 问答")
@RequestMapping("chat/qa")
public class ChatQAController {

    @Resource
    private IChatQAService qaService;
    @Resource
    private ISysFileParserService fileParserService;

    @ApiOperation(value = "应用提问(实时)", notes = "响应answer值可能为null")
    @PostMapping("/http")
    public R<ChatQuestionResponse> http(@RequestBody @Validated ChatQuestionRequest request){
        ChatQuestionResponse response = qaService.httpForApp(request);
        return R.ok(response);
    }

    @ApiOperation(value = "助手提问(推流)", notes = "响应answer值可能为null")
    @PostMapping("/stream")
    public void stream(@RequestBody @Validated ChatQuestionRequest request, HttpServletResponse response) {
        try {
            qaService.streamForAssistant(request, response);
        } catch (Exception e) {
            log.error("[助手提问] 失败", e);
            try {
                HttpSendMessageUtils.sendMessageHttpError(response, "提问失败,原因: " + e.getMessage());
                HttpSendMessageUtils.sendMessageHttpEnd(response, null);
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        } finally {
            HttpEventStream.closeStream(response);
        }
    }

    @ApiOperation(value = "模型提问(推流)", notes = "响应answer值可能为null")
    @PostMapping("/bot")
    public void botStream(@RequestBody @Validated ChatQuestionRequest request, HttpServletResponse response) {
        try {
            qaService.streamForBot(request, response);
        } catch (Exception e) {
            log.error("[模型提问] 失败", e);
            try {
                HttpSendMessageUtils.sendMessageHttpError(response, "提问失败,原因: " + e.getMessage());
                HttpSendMessageUtils.sendMessageHttpEnd(response, null);
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        } finally {
            HttpEventStream.closeStream(response);
        }
    }

    @ApiOperation(value = "推流终止", notes = "响应answer值可能为null")
    @PostMapping("/stop/{chatId}")
    public void stop(@PathVariable Long chatId) {
        qaService.streamStop(chatId);
    }

    @ApiOperation(value = "关联词", notes = "响应data值可能为null")
    @PostMapping("/keyword")
    public R<JSONObject> keyword(@RequestBody @Validated ChatKeywordRequest request){
        JSONObject response = qaService.keyword(request);
        return R.ok(response);
    }

    @ApiOperation(value = "开始文件识别", consumes = MULTIPART_FORM_DATA_VALUE, produces = APPLICATION_JSON_VALUE)
    @PostMapping("/fileTransferStart")
    public R<FileUploadResult> fileTransferStart(@Validated FileTransferStartRequest request) {
        return R.ok(fileParserService.runAsyncGet(request.getTaskId(), request.getFile(), FileParserContentTypeEnum.MD_CONTENT));
    }

    @ApiOperation(value = "终止文件识别",  produces = APPLICATION_JSON_VALUE)
    @PostMapping("/fileTransferStop")
    public R<FileUploadResult> fileTransferStop(@Validated @RequestBody FileTransferStopRequest request) {
        fileParserService.asyncStop(request.getTaskId(), FileParserTaskTypeEnum.COMMON, request.getFileId());
        return R.ok();
    }
}