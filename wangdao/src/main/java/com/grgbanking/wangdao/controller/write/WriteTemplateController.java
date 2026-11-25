package com.grgbanking.wangdao.controller.write;

import cn.hutool.core.lang.tree.Tree;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.grgbanking.wangdao.base.constant.WriteBizConstants;
import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.base.entity.RPage;
import com.grgbanking.wangdao.domain.param.write.doc.WriteDocAddReq;
import com.grgbanking.wangdao.domain.param.write.template.WriteTemplateQueryRequest;
import com.grgbanking.wangdao.domain.param.write.template.WriteTemplateRecordResponse;
import com.grgbanking.wangdao.domain.param.write.template.WriteTemplateResponse;
import com.grgbanking.wangdao.service.write.IWriteClassificationService;
import com.grgbanking.wangdao.service.write.IWriteDocService;
import com.grgbanking.wangdao.service.write.IWriteTemplateService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author huangliwen
 * @date 2025/6/11 10:04
 * @description:
 */

@Api(tags = "公文写作-模板库")
@RestController
@RequestMapping("write/template")
public class WriteTemplateController {

    @Resource
    private IWriteClassificationService classificationService;

    @Resource
    private IWriteTemplateService templateService;

    @Resource
    private IWriteDocService docService;


    @PostMapping("/pageQuery")
    @ApiOperation(value = "模板库分页查询")
    public RPage<WriteTemplateRecordResponse> pageQuery(@RequestBody WriteTemplateQueryRequest req) {
        IPage<WriteTemplateRecordResponse> res = templateService.queryPage(req);
        return RPage.build(res);
    }

    @ApiOperation(value = "获取模板库分类列表" , notes = "获取模板库分类列表")
    @GetMapping("/classification/tree")
    public R<List<Tree<Long>>> getClassifyList() {
        List<Tree<Long>> res = classificationService.getClassificationTree(WriteBizConstants.TYPE_TEMPLATE);
        return R.ok(res);
    }

    @ApiOperation(value = "查询模板详情", notes = "查询模板详情")
    @GetMapping("/{id}")
    public R<WriteTemplateResponse> getTemplateDetail(@PathVariable("id") Long id) {
        WriteTemplateResponse res = templateService.getTemplateDetail(id);
        return R.ok(res);
    }

    @ApiOperation(value = "生成我的文档")
    @PostMapping("/doc")
    public R<Long> generateDoc(@RequestBody @Validated WriteDocAddReq req) {
        Long res = docService.insertByTemplate(req);
        return R.ok(res);
    }

}
