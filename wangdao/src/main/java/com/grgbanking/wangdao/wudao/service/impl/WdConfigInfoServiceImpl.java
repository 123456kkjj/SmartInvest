package com.grgbanking.wangdao.wudao.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.grgbanking.wangdao.base.entity.RPage;
import com.grgbanking.wangdao.base.exception.BaseException;
import com.grgbanking.wangdao.wudao.entity.vo.req.*;
import com.grgbanking.wangdao.wudao.entity.vo.resp.WDConfigListResp;
import com.grgbanking.wangdao.wudao.enums.RecommendQuestionTypeEnum;
import com.grgbanking.wangdao.wudao.enums.YesOrNoEnum;
import com.grgbanking.wangdao.wudao.mapper.WdConfigInfoMapper;
import com.grgbanking.wangdao.wudao.model.WdConfigInfoPO;
import com.grgbanking.wangdao.wudao.model.WdLocalQuestionInfoPO;
import com.grgbanking.wangdao.wudao.service.WdConfigCacheService;
import com.grgbanking.wangdao.wudao.service.WdConfigInfoService;
import com.grgbanking.wangdao.wudao.service.WdLocalQuestionInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 *
 */
@Slf4j
@Service
public class WdConfigInfoServiceImpl extends ServiceImpl<WdConfigInfoMapper, WdConfigInfoPO>
    implements WdConfigInfoService {



    @Resource
    private WdLocalQuestionInfoService wdLocalQuestionInfoService;


    @Resource
    private WdConfigCacheService wdConfigCacheService;


    /**
     * 添加悟道配置信息
     * step 1: 校验对应的appId或名称是否已存在
     *      2: 如果是默认的配置，检查是否有其他默认配置存在，有则提示已存在默认配置
     *      3: 保存配置信息
     * @param req
     */
    @Override
    public void addWDConfigInfo(WDConfigAddReq req) {
        //校验对应的appId或名称是否已存在
        List<WdConfigInfoPO> list = lambdaQuery().eq(WdConfigInfoPO::getAppid, req.getAppid())
                .or().eq(WdConfigInfoPO::getName, req.getName()).list();
        if (CollUtil.isNotEmpty(list)) {
            log.error("已存在相同的配置信息, appid: {}, name: {}", req.getAppid(), req.getName());
            throw new BaseException("存在相同的AppId或名称的配置信息");
        }
        //如果是默认的配置，检查是否有其他默认配置存在，有则提示已存在默认配置
        if (YesOrNoEnum.YES.getCode().equals(req.getIsDefault())) {
            WdConfigInfoPO one = lambdaQuery().eq(WdConfigInfoPO::getIsDefault, YesOrNoEnum.YES.getCode()).one();
            if (ObjUtil.isNotNull(one)) {
                log.error("已存在默认配置信息, appid: {}, name: {}", one.getAppid(), one.getName());
                throw new BaseException("已存在默认配置信息:" + one.getName());
            }
        }
        //保存配置信息
        WdConfigInfoPO wdConfigInfoPO = BeanUtil.copyProperties(req, WdConfigInfoPO.class);
        boolean save = this.save(wdConfigInfoPO);
        if (save) {
            log.info("添加悟道配置信息成功, appid: {}, name: {}", req.getAppid(), req.getName());
        }
    }


    /**
     * 编辑悟道配置信息
     * step 1: 校验对应的appId或名称是否已存在
     *      2: 如果是默认的配置，检查是否有其他默认配置存在，有则提示已存在默认配置
     *      3: 更新配置信息
     * @param req
     */
    @Override
    public void editWDConfigInfo(WDConfigEditReq req) {
        //校验对应的appId或名称是否已存在
        List<WdConfigInfoPO> list = lambdaQuery().ne(WdConfigInfoPO::getId, req.getId())
                .and(v -> v.eq(WdConfigInfoPO::getAppid, req.getAppid())
                .or().eq(WdConfigInfoPO::getName, req.getName())).list();
        if (CollUtil.isNotEmpty(list)) {
            log.error("已存在相同的配置信息, appid: {}, name: {}", req.getAppid(), req.getName());
            throw new BaseException("存在相同的AppId或名称的配置信息");
        }
        //如果是默认的配置，检查是否有其他默认配置存在，有则提示已存在默认配置
        if (YesOrNoEnum.YES.getCode().equals(req.getIsDefault())) {
            WdConfigInfoPO one = lambdaQuery().eq(WdConfigInfoPO::getIsDefault, YesOrNoEnum.YES.getCode())
                    .ne(WdConfigInfoPO::getId, req.getId()).one();
            if (ObjUtil.isNotNull(one)) {
                log.error("已存在默认配置信息, appid: {}, name: {}", one.getAppid(), one.getName());
                throw new BaseException("已存在默认配置信息:" + one.getName());
            }
        }
        //更新配置信息
        WdConfigInfoPO wdConfigInfoPO = BeanUtil.copyProperties(req, WdConfigInfoPO.class);
        boolean update = this.updateById(wdConfigInfoPO);
        if (update) {
            log.info("编辑悟道配置信息成功, id: {}", req.getId());
        }
        //更新对应的悟道配置信息缓存
        wdConfigCacheService.updateWDConfigInfoByAppId(req.getAppid());

        if (YesOrNoEnum.YES.getCode().equals(req.getIsDefault())){
            //更新对应的默认配置信息缓存
            wdConfigCacheService.updateWDDefaultConfigInfo();
        }
    }


    /**
     * 删除悟道配置信息
     * step 1: 如果删除的配置是默认配置，则提示不能删除
     *      2: 删除配置信息
     * @param req
     */
    @Override
    public void deleteWDConfigInfo(WDConfigDeleteReq req) {
        //如果删除的配置是默认配置，则提示不能删除
        WdConfigInfoPO one = lambdaQuery().eq(WdConfigInfoPO::getId, req.getId()).one();
        if (ObjUtil.isNotNull(one) && YesOrNoEnum.YES.getCode().equals(one.getIsDefault())) {
            log.error("不能删除默认配置信息, appid: {}, name: {}", one.getAppid(), one.getName());
            throw new BaseException("不能删除默认配置信息");
        }
        //删除配置信息
        boolean remove = this.removeById(req.getId());
        if (remove) {
            log.info("删除悟道配置信息成功, id: {}", req.getId());
        }
        //删除对应的悟道配置信息缓存
        wdConfigCacheService.deleteWDConfigInfoByAppId(one.getAppid());
    }


    /**
     * 分页获取悟道配置信息列表
     * @param req
     * @return
     */
    @Override
    public RPage<WDConfigListResp> getWDConfigInfoByPage(WDConfigListReq req) {
        Page<WdConfigInfoPO> page = new Page<>(req.getPageNo(), req.getPageSize());
        QueryWrapper<WdConfigInfoPO> wrapper = new QueryWrapper<>();
        wrapper.lambda().like(StrUtil.isNotBlank(req.getName()), WdConfigInfoPO::getName, req.getName())
                .orderByDesc(WdConfigInfoPO::getCreateTime);
        //分页查询
        Page<WdConfigInfoPO> pageInfo = this.page(page, wrapper);
        List<WDConfigListResp> collect = BeanUtil.copyToList(pageInfo.getRecords(), WDConfigListResp.class);
        collect.stream().peek(v -> {
            if (RecommendQuestionTypeEnum.LOCAL_CONFIG.getCode().equals(v.getRecommendQuestionType())){
                //如果是本地配置，则查询数据库信息
                LambdaQueryWrapper<WdLocalQuestionInfoPO> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(WdLocalQuestionInfoPO::getAppid, v.getAppid());
                List<WdLocalQuestionInfoPO> localQuestionInfoList = wdLocalQuestionInfoService.list(queryWrapper);
                v.setLocalRecommendQuestions(localQuestionInfoList.stream().map(WdLocalQuestionInfoPO::getQuestion).collect(Collectors.toList()));
            }
        }).collect(Collectors.toList());
        RPage<WDConfigListResp> result = new RPage(pageInfo.getCurrent(), pageInfo.getSize(), pageInfo.getTotal(), collect);
        return result;
    }


    /**
     * 获取所有悟道配置信息列表
     * @return
     */
    @Override
    public List<WDConfigListResp> getAllWDConfigInfo() {
        List<WdConfigInfoPO> list = lambdaQuery().orderByDesc(WdConfigInfoPO::getCreateTime).list();
        List<WDConfigListResp> result = BeanUtil.copyToList(list, WDConfigListResp.class);
        result.stream().peek(v -> {
            if (RecommendQuestionTypeEnum.LOCAL_CONFIG.getCode().equals(v.getRecommendQuestionType())){
                //如果是本地配置，则查询数据库信息
                LambdaQueryWrapper<WdLocalQuestionInfoPO> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(WdLocalQuestionInfoPO::getAppid, v.getAppid());
                List<WdLocalQuestionInfoPO> localQuestionInfoList = wdLocalQuestionInfoService.list(queryWrapper);
                v.setLocalRecommendQuestions(localQuestionInfoList.stream().map(WdLocalQuestionInfoPO::getQuestion).collect(Collectors.toList()));
            }
        }).collect(Collectors.toList());
        return result;
    }


    /**
     * 配置推荐方式
     * @param req
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void configRecommendQuestion(RecommendQuestionConfigReq req) {
        //查询数据库信息
        WdConfigInfoPO wdConfigInfoPO = lambdaQuery().eq(WdConfigInfoPO::getId, req.getId()).one();
        if (ObjUtil.isNull(wdConfigInfoPO)) {
            log.error("悟道配置信息不存在, id: {}", req.getId());
            throw new BaseException("悟道配置信息不存在");
        }
        //更新配置信息
        wdConfigInfoPO.setRecommendQuestionType(req.getRecommendQuestionType());
        if (RecommendQuestionTypeEnum.CALL_SERVICE.getCode().equals(req.getRecommendQuestionType())) {
            wdConfigInfoPO.setServiceUrl(req.getServiceUrl());
        }
        boolean update = this.updateById(wdConfigInfoPO);
        if (update) {
            log.info("配置推荐问方式成功, id: {}, recommendQuestionType: {}, serviceUrl: {}", req.getId(), req.getRecommendQuestionType(), req.getServiceUrl());
        }
        //如果是本地推荐，则保存数据库
        if (RecommendQuestionTypeEnum.LOCAL_CONFIG.getCode().equals(req.getRecommendQuestionType()) && CollUtil.isNotEmpty(req.getQuestions())) {
            List<WdLocalQuestionInfoPO> list = new ArrayList<>();
            req.getQuestions().forEach(question -> {
                WdLocalQuestionInfoPO wdLocalQuestionInfoPO = new WdLocalQuestionInfoPO();
                wdLocalQuestionInfoPO.setAppid(req.getAppid());
                wdLocalQuestionInfoPO.setQuestion(question);
                list.add(wdLocalQuestionInfoPO);
            });
            //删除原有数据库信息
            LambdaQueryWrapper<WdLocalQuestionInfoPO> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(WdLocalQuestionInfoPO::getAppid, req.getAppid());
            boolean remove = wdLocalQuestionInfoService.remove(queryWrapper);
            if (!remove) {
                log.info("原先的本地推荐问信息删除失败, appid: {}", req.getAppid());
            }
            boolean b = wdLocalQuestionInfoService.saveBatch(list);
            if (!b) {
                log.info("保存本地推荐问方式失败, appid: {}, questions: {}", req.getAppid(), req.getQuestions());
            }
        }
        //更新对应的悟道配置信息缓存
        wdConfigCacheService.updateWDConfigInfoByAppId(req.getAppid());

        //如果是默认的配置，则更新对应的默认配置信息缓存
        if (YesOrNoEnum.YES.getCode().equals(wdConfigInfoPO.getIsDefault())){
            //更新对应的默认配置信息缓存
            wdConfigCacheService.updateWDDefaultConfigInfo();
        }
    }


    /**
     * 获取默认的悟道配置信息
     * @return
     */
    @Override
    public WDConfigListResp getDefaultConfig() {
        WdConfigInfoPO one = lambdaQuery().eq(WdConfigInfoPO::getIsDefault, YesOrNoEnum.YES.getCode()).last("LIMIT 1").one();
        if (ObjUtil.isNotNull(one)) {
            WDConfigListResp result = BeanUtil.copyProperties(one, WDConfigListResp.class);
            return result;
        }
        return null;
    }

}




