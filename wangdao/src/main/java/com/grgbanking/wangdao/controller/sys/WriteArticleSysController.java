package com.grgbanking.wangdao.controller.sys;

import cn.hutool.core.lang.tree.Tree;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.grgbanking.wangdao.base.constant.WriteBizConstants;
import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.base.entity.RPage;
import com.grgbanking.wangdao.domain.param.write.calssification.WriteClassificationAddRequest;
import com.grgbanking.wangdao.domain.param.write.calssification.WriteClassificationQueryRequest;
import com.grgbanking.wangdao.domain.param.write.calssification.WriteClassificationResponse;
import com.grgbanking.wangdao.domain.param.write.common.WriteDeleteRequest;
import com.grgbanking.wangdao.domain.param.write.example.WriteExampleArticleAddRequest;
import com.grgbanking.wangdao.domain.param.write.example.WriteExampleArticleQueryRequest;
import com.grgbanking.wangdao.domain.param.write.example.WriteExampleArticleResponse;
import com.grgbanking.wangdao.service.write.IWriteArticleService;
import com.grgbanking.wangdao.service.write.IWriteClassificationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.List;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE;

/**
 * @author huangliwen
 * @date 2025/6/5 9:22
 * @description:
 */

@RestController
@RequestMapping("/manage/sys/article")
@Api(tags = "公文写作-范文库后台管理")
public class WriteArticleSysController {



    @Resource
    private IWriteArticleService writeArticleService;

    @Resource
    private IWriteClassificationService classificationService;


    @ApiOperation(value = "分页查询范文", notes = "分页查询范文")
    @PostMapping("/pageQuery")
    public RPage<WriteExampleArticleResponse> queryPage(@RequestBody @Validated WriteExampleArticleQueryRequest req) {
        IPage<WriteExampleArticleResponse> res = writeArticleService.queryPage(req);
        return RPage.build(res);
    }


    @ApiOperation(value = "新增范文", notes = "新增范文")
    @PostMapping("")
    public R<Long> addArticle(@RequestBody @Validated WriteExampleArticleAddRequest req) {
        Long res = writeArticleService.addArticle(req);
        return R.ok(res);
    }

    @ApiOperation(value = "删除范文", notes = "删除范文")
    @DeleteMapping("/{id}")
    public R<Long> deleteArticle(@PathVariable("id") Long id) {
        Long res = writeArticleService.deleteArticle(id);
        return R.ok(res);
    }

    @ApiOperation(value = "修改范文", notes = "修改范文")
    @PutMapping("/{id}")
    public R<Long> updateArticle(@PathVariable Long id,@Validated @RequestBody WriteExampleArticleAddRequest req) {
        Long res = writeArticleService.updateArticle(id, req);
        return R.ok(res);
    }

    @ApiOperation(value = "查询范文详情", notes = "查询范文详情")
    @GetMapping("/{id}")
    public R<WriteExampleArticleResponse> getArticle(@PathVariable("id") Long id) {
        WriteExampleArticleResponse res = writeArticleService.getArticleDetail(id);
        return R.ok(res);
    }




    @ApiOperation(value = "分页查询分类", notes = "分页查询分类")
    @PostMapping("/classification/pageQuery")
    public RPage<WriteClassificationResponse> queryClassificationPage(@RequestBody @Validated WriteClassificationQueryRequest req) {
        req.setClassificationType(WriteBizConstants.TYPE_ARTICLE);
        IPage<WriteClassificationResponse> res = classificationService.queryPage(req);
        return RPage.build(res);
    }


    @ApiOperation(value = "新增分类", notes = "新增分类")
    @PostMapping("/classification")
    public R<Long> addClassification(@RequestBody @Validated WriteClassificationAddRequest req) {
        req.setClassificationType(WriteBizConstants.TYPE_ARTICLE);
        Long res = classificationService.addClassification(req);
        return R.ok(res);
    }
    @ApiOperation(value = "删除分类", notes = "删除分类")
    @DeleteMapping("/classification/{id}")
    public R<Long> deleteClassification(@PathVariable("id") Long id) {
        Long res = classificationService.deleteClassification(id);
        return R.ok(res);
    }

    @ApiOperation(value = "修改分类", notes = "修改分类")
    @PutMapping("/classification/{id}")
    public R<Long> updateClassification(@PathVariable Long id,@Validated @RequestBody WriteClassificationAddRequest req) {
        req.setClassificationType(WriteBizConstants.TYPE_ARTICLE);
        Long res = classificationService.updateClassification(id, req);
        return R.ok(res);
    }

    @ApiOperation(value = "获取分类树", notes = "获取分类树")
    @GetMapping("/classification/tree")
    public R<List<Tree<Long>>> getClassificationTree() {
        List<Tree<Long>> res = classificationService.getClassificationTree(WriteBizConstants.TYPE_ARTICLE);
        return R.ok(res);
    }


    @ApiOperation(value = "批量导入", notes = "批量导入",consumes = MULTIPART_FORM_DATA_VALUE, produces = APPLICATION_JSON_VALUE)
    @PostMapping("/import")
    public R<String> batchImport(@Validated MultipartFile file) throws IOException, InvalidFormatException {
        String res = writeArticleService.uploadSampleZip(file);
        return R.ok(res);
    }

    @ApiOperation(value = "批量删除范文")
    @DeleteMapping("")
    public R<Long> batchDelete(@RequestBody @Validated WriteDeleteRequest req) {
        writeArticleService.batchDelete(req);
        return R.ok();
    }

    @ApiOperation(value = "批量删除分类", notes = "批量删除分类")
    @DeleteMapping("/classification")
    public R<Long> batchDeleteClassification(@RequestBody @Validated WriteDeleteRequest req) {
        classificationService.deleteBatchClassification(req.getIds());
        return R.ok();
    }




}
