package com.grgbanking.wangdao.wudao.controller;

import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.base.entity.RPage;
import com.grgbanking.wangdao.wudao.entity.vo.req.*;
import com.grgbanking.wangdao.wudao.entity.vo.resp.WDConfigListResp;
import com.grgbanking.wangdao.wudao.service.WdConfigInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @company 广州广电运通智能科技有限公司
 * @ClassName WudaoConfigController
 * @Description
 * @Author xiaoma
 * @Date 2025/5/15 9:34
 * @Version 1.0
 *
 */
@RestController
@RequestMapping("wudao/config")
@Api(tags = "悟道配置模块")
@Slf4j
public class WudaoConfigController {



    @Resource
    private WdConfigInfoService wdConfigInfoService;



    /**
     * 添加配置信息
     * @param req
     */
    @ApiOperation(value = "添加配置信息")
    @PostMapping("/add")
    public R<Void> add(@RequestBody @Validated WDConfigAddReq req) {
        wdConfigInfoService.addWDConfigInfo(req);
        return R.ok();
    }


    /**
     * 编辑配置信息
     * @param req
     */
    @ApiOperation(value = "编辑配置信息")
    @PostMapping("/edit")
    public R<Void> edit(@RequestBody @Validated WDConfigEditReq req){
        wdConfigInfoService.editWDConfigInfo(req);
        return R.ok();
    }


    /**
     * 删除配置信息
     * @param req
     */
    @ApiOperation(value = "删除配置信息")
    @PostMapping("/delete")
    public R<Void> delete(@RequestBody @Validated WDConfigDeleteReq req) {
        wdConfigInfoService.deleteWDConfigInfo(req);
        return R.ok();
    }


    /**
     * 分页获取配置信息列表
     * @param req
     * @return
     */
    @ApiOperation(value = "分页获取配置信息列表")
    @PostMapping("/getByPage")
    public R<RPage<WDConfigListResp>> getByPage(@RequestBody @Validated WDConfigListReq req){
        RPage<WDConfigListResp> pageInfo = wdConfigInfoService.getWDConfigInfoByPage(req);
        return R.ok(pageInfo);
    }

    /**
     * 获取配置信息列表
     * @return
     */
    @ApiOperation(value = "获取所有配置信息列表")
    @PostMapping("/getAll")
    public R<List<WDConfigListResp>> getAll(){
        List<WDConfigListResp> listInfo = wdConfigInfoService.getAllWDConfigInfo();
        return R.ok(listInfo);
    }


    /**
     * 推荐问配置
     * @return
     */
    @ApiOperation(value = "推荐问配置")
    @PostMapping("/configRecommendQuestion")
    public R<Void> configRecommendQuestion(@RequestBody @Validated RecommendQuestionConfigReq req){
        wdConfigInfoService.configRecommendQuestion(req);
        return R.ok();
    }


    /**
     * 获取默认的配置信息
     * @return
     */
    @ApiOperation(value = "获取默认的配置信息")
    @PostMapping("/getDefaultConfig")
    public R<WDConfigListResp> getDefaultConfig(){
        return R.ok(wdConfigInfoService.getDefaultConfig());
    }
}
