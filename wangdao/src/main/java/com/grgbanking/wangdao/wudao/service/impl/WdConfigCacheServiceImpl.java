package com.grgbanking.wangdao.wudao.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.grgbanking.wangdao.base.entity.RPage;
import com.grgbanking.wangdao.base.exception.BaseException;
import com.grgbanking.wangdao.wudao.entity.dto.WDConfigDto;
import com.grgbanking.wangdao.wudao.entity.vo.req.WDConfigAddReq;
import com.grgbanking.wangdao.wudao.entity.vo.req.WDConfigDeleteReq;
import com.grgbanking.wangdao.wudao.entity.vo.req.WDConfigEditReq;
import com.grgbanking.wangdao.wudao.entity.vo.req.WDConfigListReq;
import com.grgbanking.wangdao.wudao.entity.vo.resp.WDConfigListResp;
import com.grgbanking.wangdao.wudao.enums.YesOrNoEnum;
import com.grgbanking.wangdao.wudao.mapper.WdConfigInfoMapper;
import com.grgbanking.wangdao.wudao.model.WdConfigInfoPO;
import com.grgbanking.wangdao.wudao.service.WdConfigCacheService;
import com.grgbanking.wangdao.wudao.service.WdConfigInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 *
 */
@Slf4j
@Service
public class WdConfigCacheServiceImpl implements WdConfigCacheService {



    @Resource
    private WdConfigInfoMapper wdConfigInfoMapper;



    /**
     * 获取默认的悟道配置信息
     */
    @Cacheable("wudaoconfig")
    @Override
    public WDConfigDto getWDDefaultConfigInfo() {
        return getWudaoDefaultConfig();
    }


    /***
     * 更新悟道配置信息
     *
     * @return
     */
    @CachePut("wudaoconfig")
    @Override
    public WDConfigDto updateWDDefaultConfigInfo() {
        return getWudaoDefaultConfig();
    }


    /**
     * 获取指定appId的悟道配置信息
     * @return
     */
    @Cacheable(value = "wudaoconfig", key = "#appId")
    @Override
    public WDConfigDto getWDConfigInfoByAppId(String appId) {
        log.info("获取悟道配置信息, appId: {}", appId);
        return getWDConfigByAppId(appId);
    }


    /**
     * 获取指定appId的悟道配置信息
     * @return
     */
    @CachePut(value = "wudaoconfig", key = "#appId")
    @Override
    public WDConfigDto updateWDConfigInfoByAppId(String appId) {
        log.info("更新悟道配置信息, appId: {}", appId);
        return getWDConfigByAppId(appId);
    }


    /**
     * 删除指定appId的悟道配置信息
     * @param appId
     */
    @CacheEvict(value = "wudaoconfig", key = "#appId")
    @Override
    public void deleteWDConfigInfoByAppId(String appId) {

    }

    /**
     * 根据appid获取悟道配置信息
     * @param appId
     * @return
     */
    private WDConfigDto getWDConfigByAppId(String appId) {
        LambdaQueryWrapper<WdConfigInfoPO> lambdaQuery = new LambdaQueryWrapper<>();
        lambdaQuery.eq(WdConfigInfoPO::getAppid, appId);
        WdConfigInfoPO one = wdConfigInfoMapper.selectOne(lambdaQuery);
        if (ObjUtil.isNull(one)) {
            log.error("悟道配置信息不存在, appId: {}", appId);
            throw new BaseException("悟道配置信息不存在");
        }
        WDConfigDto wdConfigDto = BeanUtil.copyProperties(one, WDConfigDto.class);
        return wdConfigDto;
    }

    /**
     * 获取默认的悟道配置信息
     * @return
     */
    private WDConfigDto getWudaoDefaultConfig() {
        //查询数据库信息
        LambdaQueryWrapper<WdConfigInfoPO> lambdaQuery = new LambdaQueryWrapper<>();
        lambdaQuery.eq(WdConfigInfoPO::getIsDefault, YesOrNoEnum.YES.getCode());
        WdConfigInfoPO defaultConfig = wdConfigInfoMapper.selectOne(lambdaQuery);
        if (ObjUtil.isNull(defaultConfig)) {
            log.error("悟道默认配置信息不存在, 获取最早创建的配置信息");
            lambdaQuery.clear();
            lambdaQuery.orderByAsc(WdConfigInfoPO::getCreateTime).last("LIMIT 1");
            WdConfigInfoPO earliestConfig = wdConfigInfoMapper.selectOne(lambdaQuery);
            if (ObjUtil.isNull(earliestConfig)) {
                throw new BaseException("悟道最早创建的配置信息不存在");
            }
            WDConfigDto wdConfigDto = BeanUtil.copyProperties(earliestConfig, WDConfigDto.class);
            log.info("获取悟道默认配置信息: {}", JSONUtil.toJsonStr(wdConfigDto));
            return wdConfigDto;
        }else {
            WDConfigDto wdConfigDto = BeanUtil.copyProperties(defaultConfig, WDConfigDto.class);
            log.info("获取悟道默认配置信息: {}", JSONUtil.toJsonStr(wdConfigDto));
            return wdConfigDto;
        }
    }
}




