package com.grgbanking.wangdao.controller.write;

import cn.hutool.core.lang.tree.Tree;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.grgbanking.wangdao.base.constant.WriteBizConstants;
import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.base.entity.RPage;
import com.grgbanking.wangdao.base.security.AuthenticationContextHolder;
import com.grgbanking.wangdao.domain.model.WriteSentence;
import com.grgbanking.wangdao.domain.param.write.sentence.WriteSentenceQueryRequest;
import com.grgbanking.wangdao.domain.param.write.sentence.WriteSentenceResponse;
import com.grgbanking.wangdao.domain.param.write.sentence.WriteSentenceSearchRequest;
import com.grgbanking.wangdao.service.write.IWriteClassificationService;
import com.grgbanking.wangdao.service.write.IWriteSentenceService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author huangliwen
 * @date 2025/6/3 8:20
 * @description: 公文写作-金句库
 */
@Api(tags = "公文写作-金句库")
@RestController
@RequestMapping("/write/sentence")
public class WriteSentenceController {


    @Resource
    private IWriteSentenceService sentenceService;


    @Resource
    private IWriteClassificationService classificationService;

    @ApiOperation(value = "分页查询金句库", notes = "分页查询金句库")
    @PostMapping("/pageQuery")
    public RPage<WriteSentenceResponse> pageQuery(@RequestBody @Validated WriteSentenceQueryRequest req) {
        req.setUserId(AuthenticationContextHolder.getUserId());
        IPage<WriteSentenceResponse> res = sentenceService.queryPage(req);
        return RPage.build(res);
    }

    @ApiOperation(value = "分页查询我的收藏列表")
    @PostMapping("/myFavor/pageQuery")
    public RPage<WriteSentenceResponse> myFavorPageQuery(@RequestBody @Validated WriteSentenceQueryRequest req) {
        req.setUserId(AuthenticationContextHolder.getUserId());
        IPage<WriteSentenceResponse> res = sentenceService.queryMyFavorPage(req);
        return RPage.build(res);
    }


    @ApiOperation(value = "获取金句库分类列表" , notes = "获取金句库分类列表")
    @GetMapping("/classification/tree")
    public R<List<Tree<Long>>> getClassifyList() {
        List<Tree<Long>> res = classificationService.getClassificationTree(WriteBizConstants.TYPE_SENTENCE);
        return R.ok(res);
    }



    @ApiOperation(value = "收藏金句", notes = "收藏金句")
    @GetMapping("/favor")
    public R<Long> collectSentence(@RequestParam @ApiParam(value = "金句ID") Long id) {
        Long res = sentenceService.favorSentence(id);
        return R.ok(res);
    }
    @ApiOperation(value = "取消收藏金句", notes = "取消收藏金句")
    @GetMapping("/unFavor")
    public R<Long> cancelCollectSentence(@RequestParam @ApiParam(value = "金句ID") Long id) {
        Long res = sentenceService.unFavorSentence(id);
        return R.ok(res);
    }

    @ApiOperation(value = "灵感金句", notes = "金句推荐")
    @PostMapping("/suggesstion")
    public R<List<WriteSentence>> inspirationSentence(@RequestBody @Validated WriteSentenceSearchRequest req) {
        List<WriteSentence> suggesstionSentence = sentenceService.getSuggesstionSentence(req);
        return R.ok(suggesstionSentence);
    }

    @ApiOperation(value = "融合金句", notes = "融合金句")
    @PostMapping("/merge")
    public R<String> mergeSentence(@RequestBody @Validated WriteSentenceSearchRequest req) {
        String mergeSentence = sentenceService.mergeSentence(req);
        return R.ok(mergeSentence);
    }



}
