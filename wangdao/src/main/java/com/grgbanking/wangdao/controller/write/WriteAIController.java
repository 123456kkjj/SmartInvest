package com.grgbanking.wangdao.controller.write;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.base.entity.RPage;
import com.grgbanking.wangdao.domain.param.chat.WriteExportRequest;
import com.grgbanking.wangdao.domain.param.write.ai.*;
import com.grgbanking.wangdao.domain.param.write.doc.*;
import com.grgbanking.wangdao.domain.param.write.proofread.WriteProofreadAIReq;
import com.grgbanking.wangdao.domain.param.write.proofread.WriteProofreadAIResp;
import com.grgbanking.wangdao.domain.param.write.template.WriteTemplateWatchAIData;
import com.grgbanking.wangdao.domain.param.write.template.WriteTemplateWatchWebReq;
import com.grgbanking.wangdao.service.write.IWriteAIService;
import com.grgbanking.wangdao.service.write.IWriteChatService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.poi.poifs.filesystem.DirectoryEntry;
import org.apache.poi.poifs.filesystem.POIFSFileSystem;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import javax.annotation.Resource;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.ByteArrayInputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.List;

/**
 * @author ryan
 */
@RestController
@Api(tags = "公文写作 - 生成")
@RequestMapping("write/ai")
public class WriteAIController {

    @Resource
    private IWriteAIService baseService;

    @Resource
    private IWriteChatService chatService;

    @ApiOperation(value = "摘要生成")
    @PostMapping(value = "/summary")
    public R<WriteSummaryWebResp> summary(@RequestBody @Validated WriteSummaryWebReq req){
        return R.ok(baseService.summary(req));
    }

    @ApiOperation(value = "大纲生成")
    @PostMapping(value = "/outline")
    public R<WriteOutlineWebResp> outlineGenerate(@RequestBody @Validated WriteOutlineWebReq req){
        return R.ok(baseService.outlineGenerate(req));
    }

    @ApiOperation(value = "大纲保存")
    @PutMapping(value = "/outline")
    public R<Boolean> outlineSave(@RequestBody @Validated WriteOutlineSaveReq req){
        return R.ok(baseService.outlineSave(req));
    }

    @ApiOperation(value = "文章生成")
    @PostMapping("/article")
    public Flux<ServerSentEvent<String>> article(@RequestBody @Validated WriteArticleWebReq req) {
        return baseService.article(req);
    }

    @ApiOperation(value = "文章润色")
    @PostMapping("/modify")
    public Flux<ServerSentEvent<String>> modify(@RequestBody @Validated WriteModifyRequest req) {
        return baseService.modify(req);
    }

    @ApiOperation(value = "AI助手")
    @PostMapping("/ai-chat")
    public Flux<ServerSentEvent<String>> aiChat(@RequestBody @Validated WriteChatReq req) {
        return baseService.aiChat(req);
    }

    @ApiOperation(value = "文章校对")
    @PostMapping("/proofread")
    public R<WriteProofreadAIResp> proofread(@RequestBody @Validated WriteProofreadAIReq req) {
        return R.ok(baseService.proofread(req));
    }

    @ApiOperation(value = "基于模板写作")
    @PostMapping("/writeWithTemplate")
    public R<List<WriteTemplateWatchAIData>> writeWithTemplate(@RequestBody @Validated WriteTemplateWatchWebReq req) {
        return R.ok(baseService.writeWithTemplate(req));
    }

    @ApiOperation(value = "关键词生成")
    @PostMapping("/keywordsGenerate")
    public R<List<String>> keywordsGenerate(@RequestBody @Validated WriteKeywordsGenerateAIReq req) {
        return R.ok(baseService.keywordsGenerate(req));
    }

    @ApiOperation(value = "推流终止", notes = "响应answer值可能为null")
    @PostMapping("/stop/{writeId}")
    public R<String> streamStop(@PathVariable String writeId) {
        baseService.streamStop(writeId);
        return R.ok();
    }

    @ApiOperation(value = "文章保存")
    @PostMapping("/docSave")
    public R<Boolean> save(@RequestBody @Valid WriteDocSaveReq req) {
        baseService.saveContent(req);
        return R.ok(Boolean.TRUE);
    }



    /**
     * 导出Word
     */
    @ApiOperation(value = "导出Word")
    @PostMapping("/exportWord")
    public void exportWord(@RequestBody WriteExportRequest params, HttpServletRequest request, HttpServletResponse response) throws Exception {
        ByteArrayInputStream byteArrayInputStream = null;
        POIFSFileSystem poifsFileSystem = null;
        ServletOutputStream servletOutputStream = null;
        try {
            byte b[] = params.getContent().getBytes("GBK"); //这里是必须要设置编码的，不然导出中文就会乱码。
            byteArrayInputStream = new ByteArrayInputStream(b);//将字节数组包装到流中
            poifsFileSystem = new POIFSFileSystem();
            DirectoryEntry directory = poifsFileSystem.getRoot();
            directory.createDocument("WordDocument", byteArrayInputStream); //该步骤不可省略，否则会出现乱码。
            //输出文件
            request.setCharacterEncoding("utf-8");
            response.setContentType("application/msword");//导出word格式
            response.addHeader("Content-Disposition", "attachment;filename=" + setFileDownloadHeader(request, params.getTitle()) + ".doc");
            servletOutputStream = response.getOutputStream();
            poifsFileSystem.writeFilesystem(servletOutputStream);
        } catch (Exception e) {
            throw e;
        } finally {
            byteArrayInputStream.close();
            servletOutputStream.close();
            poifsFileSystem.close();
        }
    }


    @ApiOperation(value = "获取ai助手聊天记录")
    @PostMapping("/chat/history/{docId}")
    public RPage<WriteChatData> getChatHistory(@PathVariable Long docId, @RequestBody WriteChatReq req) {
        Page<WriteChatData> res = chatService.getChatDataByDocId(docId,req);
        return RPage.build(res);
    }


    @ApiOperation(value = "查询是否有聊天记录")
    @GetMapping("/chat/exist")
    public R<Boolean> chatExist(@RequestParam("docId") Long docId) {
        return R.ok(chatService.chatExist(docId));
    }



    // 适配浏览器
    public static String setFileDownloadHeader(HttpServletRequest request, String fileName) throws UnsupportedEncodingException {
        String agent = request.getHeader("USER-AGENT");
        String filename;
        if (agent.contains("MSIE")) {
            filename = URLEncoder.encode(fileName, "utf-8");
            filename = filename.replace("+", " ");
        } else if (agent.contains("Firefox")) {
            filename = new String(fileName.getBytes(), "ISO8859-1");
        } else if (agent.contains("Chrome")) {
            filename = URLEncoder.encode(fileName, "utf-8");
        } else {
            filename = URLEncoder.encode(fileName, "utf-8");
        }

        return filename;
    }

}