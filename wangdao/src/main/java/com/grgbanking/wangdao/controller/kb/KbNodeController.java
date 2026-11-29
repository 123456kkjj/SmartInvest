package com.grgbanking.wangdao.controller.kb;

import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.domain.param.file.GetFileInfoDetailResponse;
import com.grgbanking.wangdao.domain.param.kb.KbFileUploadReq;
import com.grgbanking.wangdao.domain.param.kb.KbFolderCreateReq;
import com.grgbanking.wangdao.domain.param.kb.KbNodeListReq;
import com.grgbanking.wangdao.domain.param.kb.KbNodeResp;
import com.grgbanking.wangdao.domain.param.kb.KbRetrieveReq;
import com.grgbanking.wangdao.domain.param.kb.KbRetrieveResp;
import com.grgbanking.wangdao.domain.param.write.common.WriteDeleteRequest;
import com.grgbanking.wangdao.service.kb.IKbNodeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;

/**
 * 知识库 Controller
 *
 * @author wuzefan
 * @date 2026-09-08
 */
@Api(tags = "知识库")
@Slf4j
@Validated
@RestController
@RequestMapping("knowledge")
public class KbNodeController {

    @Autowired
    private IKbNodeService kbNodeService;

    @ApiOperation("列表查询")
    @PostMapping("/getList")
    public R<List<KbNodeResp>> getList(@RequestBody @Valid KbNodeListReq req) {
        return R.ok(kbNodeService.getList(req));
    }

    @ApiOperation("新建文件夹")
    @PostMapping("/createFolder")
    public R<String> createFolder(@RequestBody @Valid KbFolderCreateReq req) {
        try {
            kbNodeService.createFolder(req);
        } catch (Exception e) {
            return R.fail(e.getMessage());
        }
        return R.ok("新建文件夹成功");
    }

    @ApiOperation("上传文件或文件夹")
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<String> upload(KbFileUploadReq req) {
        try {
            filterFile(req);
            if (req.getFiles() == null || req.getFiles().length == 0) {
                return R.fail("无符合条件的文件");
            }
            kbNodeService.upload(req);
            return R.ok("上传成功");
        } catch (Exception e) {
            return R.fail(e.getMessage());
        }
    }

    @ApiOperation("批量删除")
    @DeleteMapping("/del")
    public R<String> del(@RequestBody WriteDeleteRequest req) {
        kbNodeService.del(req.getIds());
        return R.ok("删除成功");
    }

    @ApiOperation("按选定文件检索")
    @PostMapping("/retrieve")
    public R<KbRetrieveResp> retrieve(@RequestBody @Valid KbRetrieveReq req) {
        return R.ok(kbNodeService.retrieve(req));
    }

    @ApiOperation("文件预览")
    @GetMapping("/preview/{id}")
    public R<GetFileInfoDetailResponse> preview(@PathVariable("id") Long id) {
        return R.ok(kbNodeService.preview(id));
    }

    @ApiOperation("刷新索引状态")
    @PostMapping("/refreshStatus")
    public R<String> refreshStatus() {
        kbNodeService.syncIndexStatus();
        return R.ok();
    }

    @ApiOperation("个人版重建本地索引")
    @PostMapping("/reindex")
    public R<String> reindex() {
        try {
            int count = kbNodeService.reindexLocal();
            return R.ok("已提交 " + count + " 个文件重建索引");
        } catch (Exception e) {
            return R.fail(e.getMessage());
        }
    }

    /**
     * 上传类型限制（与Dify支持格式保持一致）
     */
    public void filterFile(KbFileUploadReq req) {
        MultipartFile[] files = req.getFiles();
        List<MultipartFile> result = new ArrayList<>();
        if (files != null && files.length > 0) {
            for (MultipartFile f : files) {
                String originalFilename = f.getOriginalFilename();
                if (originalFilename.endsWith(".pdf") ||
                        originalFilename.endsWith(".doc") ||
                        originalFilename.endsWith(".docx") ||
                        originalFilename.endsWith(".txt") ||
                        originalFilename.endsWith(".md")
                ) {
                    result.add(f);
                }
            }
        }
        req.setFiles(result.toArray(new MultipartFile[0]));
    }
}