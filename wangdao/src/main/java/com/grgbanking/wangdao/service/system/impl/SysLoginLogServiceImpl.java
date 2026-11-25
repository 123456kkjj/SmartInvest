package com.grgbanking.wangdao.service.system.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.grgbanking.wangdao.converter.SysLoginLogConverter;
import com.grgbanking.wangdao.domain.model.SysLoginLog;
import com.grgbanking.wangdao.domain.param.login.GetLoginLogListRequest;
import com.grgbanking.wangdao.domain.param.login.SysLoginLogModel;
import com.grgbanking.wangdao.mapper.SysLoginLogMapper;
import com.grgbanking.wangdao.service.system.ISysLoginLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysLoginLogServiceImpl extends ServiceImpl<SysLoginLogMapper,SysLoginLog>
            implements ISysLoginLogService {

    private final SysLoginLogConverter baseConverter;

    @Override
    public IPage<SysLoginLogModel> pageQuery(GetLoginLogListRequest request) {
        IPage<SysLoginLog> page = new Page<>(request.getPageNo(), request.getPageSize());

        IPage<SysLoginLog> iPage = this.baseMapper.selectPage(page, Wrappers.<SysLoginLog>lambdaQuery()
                .eq(Objects.nonNull(request.getStatus()), SysLoginLog::getStatus, request.getStatus())
                .eq(Objects.nonNull(request.getWay()), SysLoginLog::getWay, request.getWay())
                .eq(StringUtils.isNotBlank(request.getIp()), SysLoginLog::getIp, request.getIp())
                .eq(StringUtils.isNotBlank(request.getUsername()), SysLoginLog::getUsername, request.getUsername())
                .like(StringUtils.isNotBlank(request.getRemark()), SysLoginLog::getRemark, request.getRemark())
                .orderByDesc(SysLoginLog::getId)
        );

        //构建返回结果
        Page<SysLoginLogModel> result = new Page<>(iPage.getCurrent(), iPage.getSize(), iPage.getTotal());
        result.setRecords(baseConverter.entitiesToResponses(iPage.getRecords()));
        return result;
    }
}
