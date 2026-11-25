package com.grgbanking.wangdao.controller.write;

import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.base.entity.RPage;
import com.grgbanking.wangdao.domain.param.write.common.WriteDeleteRequest;
import com.grgbanking.wangdao.domain.param.write.image.*;
import com.grgbanking.wangdao.service.write.IWriteImageLibraryService;
import com.grgbanking.wangdao.service.write.IWriteImageService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Api(tags = "公文写作-图片库")
@Slf4j
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/write/image/library")
public class WriteImageLibraryController {

    private final IWriteImageLibraryService libraryService;
    private final IWriteImageService imageService;

    @ApiOperation("新建图库")
    @PostMapping("/create")
    public R<Long> create(@RequestBody @Validated WriteImageLibrarySaveRequest req) {
        return R.ok(libraryService.create(req));
    }

    @ApiOperation("修改图库")
    @PostMapping("/update/{id}")
    public R<String> update(@PathVariable("id") Long id, @RequestBody @Validated WriteImageLibrarySaveRequest req) {
        libraryService.update(id, req);
        return R.ok("修改成功");
    }

    @ApiOperation("分页查询图库")
    @PostMapping("/pageQuery")
    public RPage<WriteImageLibraryResponse> pageQuery(@RequestBody @Validated WriteImageLibraryQueryRequest req) {
        return RPage.build(libraryService.pageQuery(req));
    }

    @ApiOperation("删除图库")
    @DeleteMapping("/del")
    public R<String> del(@RequestBody @Validated WriteDeleteRequest req) {
        libraryService.del(req);
        return R.ok("删除成功");
    }

    @ApiOperation("上传图片")
    @PostMapping("/image/upload")
    public R<String> upload(@Validated WriteImageUploadRequest req) {
        imageService.upload(req);
        return R.ok("上传成功");
    }

    @ApiOperation("分页查询图片")
    @PostMapping("/image/pageQuery")
    public RPage<WriteImageResponse> imagePageQuery(@RequestBody @Validated WriteImageQueryRequest req) {
        return RPage.build(imageService.pageQuery(req));
    }

    @ApiOperation("删除图片")
    @DeleteMapping("/image/del")
    public R<String> imageDel(@RequestBody @Validated WriteDeleteRequest req) {
        imageService.del(req);
        return R.ok("删除成功");
    }

    @ApiOperation("文档抽图")
    @PostMapping("/image/extract")
    public R<String> extract(@Validated WriteImageExtractRequest req) {
        int count = imageService.extractFromDoc(req);
        return R.ok("成功抽取" + count + "张图片");
    }
}