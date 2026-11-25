package com.grgbanking.wangdao.controller.write;

import cn.hutool.core.lang.tree.Tree;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.grgbanking.wangdao.base.constant.WriteBizConstants;
import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.base.entity.RPage;
import com.grgbanking.wangdao.base.security.AuthenticationContextHolder;
import com.grgbanking.wangdao.domain.param.write.example.WriteExampleArticleQueryRequest;
import com.grgbanking.wangdao.domain.param.write.example.WriteExampleArticleResponse;
import com.grgbanking.wangdao.service.write.IWriteArticleService;
import com.grgbanking.wangdao.service.write.IWriteClassificationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author huangliwen
 * @date 2025/6/10 16:07
 * @description:
 */

@Api(tags = "公文写作-范文库")
@RestController
@RequestMapping("/write/article")
public class WriteArticleController {


    @Resource
    private IWriteClassificationService classificationService;

    @Resource
    private IWriteArticleService articleService;

    @ApiOperation(value = "分页查询范文库", notes = "分页查询范文库")
    @PostMapping("/pageQuery")
    public RPage<WriteExampleArticleResponse> pageQuery(@RequestBody @Validated WriteExampleArticleQueryRequest req) {
        req.setUserId(AuthenticationContextHolder.getUserId());
        IPage<WriteExampleArticleResponse> res = articleService.queryPage(req);
        return RPage.build(res);
    }

    @ApiOperation(value = "分页查询我的收藏列表")
    @PostMapping("/myFavor/pageQuery")
    public RPage<WriteExampleArticleResponse> myFavorPageQuery(@RequestBody @Validated WriteExampleArticleQueryRequest req) {
        IPage<WriteExampleArticleResponse> res = articleService.queryMyFavorPage(req);
        return RPage.build(res);
    }

    @ApiOperation(value = "获取范文库分类列表" , notes = "获取范文库分类列表")
    @GetMapping("/classification/tree")
    public R<List<Tree<Long>>> getClassifyList() {
        List<Tree<Long>> res = classificationService.getClassificationTree(WriteBizConstants.TYPE_ARTICLE);
        return R.ok(res);
    }


    @ApiOperation(value = "查询范文详情",notes = "查询范文详情")
    @GetMapping("/{id}")
    public R<WriteExampleArticleResponse> getArticleDetail(@PathVariable @ApiParam(value = "范文ID") Long id) {
        WriteExampleArticleResponse res = articleService.getArticleDetail(id);
        return R.ok(res);
    }



    @ApiOperation(value = "收藏范文", notes = "收藏范文")
    @GetMapping("/favor")
    public R<Long> collectSentence(@RequestParam @ApiParam(value = "范文ID") Long id) {
        Long res = articleService.favorArticle(id);
        return R.ok(res);
    }
    @ApiOperation(value = "取消收藏范文", notes = "取消收藏范文")
    @GetMapping("/unFavor")
    public R<Long> cancelCollectSentence(@RequestParam @ApiParam(value = "范文ID") Long id) {
        Long res = articleService.unFavorArticle(id);
        return R.ok(res);
    }


    @ApiOperation(value = "根据关键词获取参考文档", notes = "根据关键词获取参考文档")
    @GetMapping("/suggesstion")
    public R<List<WriteExampleArticleResponse>> getSuggestion(@RequestParam String keyword) {
        List<WriteExampleArticleResponse> res = articleService.getSuggesstionArticle(keyword);
        return R.ok(res);
    }




}
