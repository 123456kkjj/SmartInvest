package com.grgbanking.wangdao.controller.sys;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.base.entity.RPage;
import com.grgbanking.wangdao.base.exception.BaseException;
import com.grgbanking.wangdao.domain.param.file.FileUploadResult;
import com.grgbanking.wangdao.domain.param.file.GetFileInfoDetailResponse;
import com.grgbanking.wangdao.domain.param.file.GetFileInfoListRequest;
import com.grgbanking.wangdao.service.system.ISysFileInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

import static org.springframework.http.MediaType.*;

@Api(tags = "管理 - 文件")
@RestController
@RequestMapping("/manage/sys/files")
@RequiredArgsConstructor
@Slf4j
public class SysFileInfoController {

    private final ISysFileInfoService fileInfoService;

    @ApiOperation(value = "查询endpoint", produces = APPLICATION_JSON_VALUE)
    @GetMapping("/getEndpoint")
    public R<String> getEndpoint() {
        return R.ok(fileInfoService.getEndpoint());
    }

    @ApiOperation(value = "创建桶", consumes = MULTIPART_FORM_DATA_VALUE, produces = APPLICATION_JSON_VALUE, notes = "测试中")
    @PostMapping("/buckets")
    public R createBucket(@ApiParam(name = "bucketName", value = "桶名称", required = true)
                                     @RequestParam String bucketName) {
        fileInfoService.createBucket(bucketName);
        return R.ok(bucketName);
    }

    @ApiOperation(value = "删除桶", produces = APPLICATION_JSON_VALUE, notes = "测试中")
    @DeleteMapping("/buckets/{bucketName}")
    public R removeBucket(@ApiParam(name = "bucketName", value = "桶名称", required = true)
                                     @PathVariable String bucketName) {
        fileInfoService.removeBucket(bucketName);
        return R.ok(bucketName);
    }

    @ApiOperation(value = "查询文件详情", produces = APPLICATION_JSON_VALUE, notes = "测试中")
    @GetMapping("/{id}")
    public R<GetFileInfoDetailResponse> getFileById(@ApiParam(name = "id", value = "文件主键", required = true) @PathVariable Long id) {
        return R.ok(fileInfoService.getFileById(id));
    }

    @ApiOperation(value = "根据id分页查询", produces = APPLICATION_JSON_VALUE, notes = "测试中")
    @PostMapping("/getByIdList")
    public RPage<GetFileInfoDetailResponse> getFilePage(@ApiParam(name = "request", value = "文件信息列表分页查询参数", required = true)
                                                                     @Validated @RequestBody GetFileInfoListRequest request) {
        IPage<GetFileInfoDetailResponse> result = fileInfoService.getFilePage(request, true);
        return RPage.build(result);
    }

    @ApiOperation(value = "分页查询", produces = APPLICATION_JSON_VALUE, notes = "测试中")
    @PostMapping("/pageQuery")
    public RPage<GetFileInfoDetailResponse> pageQuery(@ApiParam(name = "request", value = "文件信息列表分页查询参数", required = true)
                                                        @Validated @RequestBody GetFileInfoListRequest request) {
        IPage<GetFileInfoDetailResponse> result = fileInfoService.getFilePage(request, false);
        return RPage.build(result);
    }

    @ApiOperation(value = "下载文件（InputStream）", produces = APPLICATION_OCTET_STREAM_VALUE, notes = "测试中")
    @GetMapping("/{id}/stream")
    @ResponseBody
    public ResponseEntity<InputStreamResource> getFileInputStreamById(
            @ApiParam(name = "id", value = "文件主键", required = true) @PathVariable Long id) {
        return fileInfoService.getFileInputStreamById(id);
    }

    @ApiOperation(value = "下载文件（byte[]）", produces = APPLICATION_OCTET_STREAM_VALUE, notes = "测试中")
    @GetMapping("/{id}/bytes")
    @ResponseBody
    public ResponseEntity<byte[]> getFileByteArrayById(
            @ApiParam(name = "id", value = "文件主键", required = true) @PathVariable Long id) {
        return fileInfoService.getFileByteArrayById(id);
    }


    @ApiOperation(value = "上传文件", consumes = MULTIPART_FORM_DATA_VALUE, produces = APPLICATION_JSON_VALUE, notes = "测试中")
    @PostMapping
    public R<FileUploadResult> uploadFile(@ApiParam(name = "file", value = "文件", required = true)
                                         @RequestPart(value = "file") MultipartFile file) {
        try {
            return R.ok(fileInfoService.uploadFile(file));
        } catch (IOException e) {
            log.error("上传文件异常", e);
            throw new BaseException(String.format("上传文件异常：%s", e.getMessage()));
        }
    }

    @ApiOperation(value = "删除文件", produces = APPLICATION_JSON_VALUE, notes = "测试中")
    @DeleteMapping("/{id}")
    public R<Long> deleteFileById(@PathVariable Long id) {
        fileInfoService.deleteFileById(id);
        return R.ok(id);
    }

    @ApiOperation(value = "删除多个文件", produces = APPLICATION_JSON_VALUE)
    @DeleteMapping("/batchDelete")
    public R<List<Long>> deleteFileByIds(@RequestParam List<Long> ids) {
        for (Long id : ids) {
            fileInfoService.deleteFileById(id);
        }
        return R.ok(ids);
    }

}

