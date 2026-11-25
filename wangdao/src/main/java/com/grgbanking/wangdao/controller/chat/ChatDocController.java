package com.grgbanking.wangdao.controller.chat;

import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.domain.model.ChatWrite;
import com.grgbanking.wangdao.domain.param.chat.*;
import com.grgbanking.wangdao.service.chat.IChatDocService;
import com.grgbanking.wangdao.utils.HttpEventStream;
import com.grgbanking.wangdao.utils.HttpSendMessageUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.apache.poi.poifs.filesystem.DirectoryEntry;
import org.apache.poi.poifs.filesystem.POIFSFileSystem;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.List;

/**
 * @author
 */
@RestController
@Api(tags = "聊天 - 写作助手")
@RequestMapping("chat/doc")
public class ChatDocController {

    @Resource
    private IChatDocService baseService;

    @ApiOperation(value = "写作")
    @PostMapping("/write")
    public void write(@RequestBody @Validated ChatWriteRequest request, HttpServletResponse response) {
        try {
            baseService.write(request, response);
        } catch (Exception e) {
            try {
                HttpSendMessageUtils.sendMessageHttpError(response, "写作失败,原因: " + e.getMessage());
                HttpSendMessageUtils.sendMessageHttpEnd(response, null);
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        } finally {
            HttpEventStream.closeStream(response);
        }
    }

    @ApiOperation(value = "写作终止", notes = "响应answer值可能为null")
    @PostMapping("/stop/{chatId}")
    public void stop(@PathVariable Long chatId) {
        baseService.writeStop(chatId);
    }

    @ApiOperation(value = "生成大纲")
    @PostMapping(value = "/outline")
    public R<ChatOutlineResponse> outline(@RequestBody @Validated ChatOutlineRequest request){
        return R.ok(baseService.outline(request));
    }

    @ApiOperation(value = "保存问答文档")
    @PostMapping("/save")
    public R<Long> save(@RequestBody @Validated SaveArticleRequest request){
        return R.ok(baseService.saveOrUpdate(request));
    }

    @ApiOperation(value = "删除问答文档")
    @DeleteMapping("/{id}/remove")
    public R<Void> remove(@ApiParam("问答文档主键") @PathVariable Long id){
        baseService.delete(id);
        return R.ok();
    }

    @ApiOperation(value = "查询问答文档列表")
    @PostMapping("/list")
    public R<List<GetArticleResponse>> listArticle(@RequestBody GetArticleRequest request) {
        return R.ok(baseService.listArticle(request));
    }

    @ApiOperation(value = "查询问答文档")
    @GetMapping("/{id}")
    public R<GetArticleResponse> getDoc(@ApiParam("问答文档主键") @PathVariable Long id) {
        return R.ok(baseService.getDoc(id));
    }

    @ApiOperation(value = "查询写作记录")
    @GetMapping("/writeRecords")
    public R<List<ChatWrite>> writeRecords(@ApiParam(value = "流水号", required = true) @RequestParam String chatNo,
                                           @ApiParam(value = "写作类型", required = true) @RequestParam String writeType) {
        return R.ok(baseService.writeRecords(chatNo, writeType));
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