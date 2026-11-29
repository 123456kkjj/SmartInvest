package com.grgbanking.wangdao.service.system.impl;

import cn.hutool.core.lang.Assert;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.grgbanking.wangdao.base.constant.SysConfigEnum;
import com.grgbanking.wangdao.converter.SysConfigConverter;
import com.grgbanking.wangdao.domain.model.SysConfig;
import com.grgbanking.wangdao.domain.param.config.PageQuerySysConfig;
import com.grgbanking.wangdao.domain.param.config.SysConfigSaveRequest;
import com.grgbanking.wangdao.domain.param.config.SysConfigViewResp;
import com.grgbanking.wangdao.mapper.SysConfigMapper;
import com.grgbanking.wangdao.service.system.ISysConfigService;
import cn.hutool.core.util.StrUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Objects;

/**
 * @author futikang
 */
@Service
public class SysConfigServiceImpl extends ServiceImpl<SysConfigMapper, SysConfig> implements ISysConfigService {

    @Autowired
    private SysConfigConverter sysConfigConverter;

    @Override
    public List<SysConfig> queryList(PageQuerySysConfig request) {
        return this.baseMapper.selectList(Wrappers.<SysConfig>lambdaQuery()
                .eq(StrUtil.isNotBlank(request.getParamCode()), SysConfig::getParamCode, request.getParamCode())
                .eq(Objects.nonNull(request.getParamType()), SysConfig::getParamType, request.getParamType())
                .eq(Objects.nonNull(request.getStatus()), SysConfig::getStatus, request.getStatus())
        );
    }

    public List<SysConfigViewResp> queryByType(Integer type, String paramCode) {
        return sysConfigConverter.entitiesToDetailResponses(
                this.baseMapper.selectList(Wrappers.<SysConfig>lambdaQuery().eq(SysConfig::getParamType, type)
                        .eq(Objects.nonNull(paramCode), SysConfig::getParamCode, paramCode))
        );
    }

    @Override
    public IPage<SysConfig> pageQuery(PageQuerySysConfig request) {
        Page<SysConfig> page = new Page<>(request.getPageNo(), request.getPageSize());
        return this.baseMapper.selectPage(page, Wrappers.<SysConfig>lambdaQuery()
                .like(StrUtil.isNotBlank(request.getParamCode()), SysConfig::getParamCode, request.getParamCode())
                .eq(Objects.nonNull(request.getParamType()), SysConfig::getParamType, request.getParamType())
                .eq(Objects.nonNull(request.getStatus()), SysConfig::getStatus, request.getStatus())
        );
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void createSysConfig(SysConfigSaveRequest request) {
        this.getNotNullByParamCode(null, request);
        SysConfig result = sysConfigConverter.saveRequestToEntity(request);
        this.save(result);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateSysConfig(Long id, SysConfigSaveRequest request) {
        SysConfig entity = this.getNotNullById(id);
        this.getNotNullByParamCode(id, request);
        sysConfigConverter.updateRequestToEntity(request, entity);
        this.updateById(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteSysConfigById(Long id) {
        SysConfig entity = this.getNotNullById(id);

        String paramCode = entity.getParamCode();
        Assert.isFalse(SysConfigEnum.ARRAYS.contains(paramCode), "系统内置配置，无法删除");

        this.baseMapper.deleteById(id);
    }

    public SysConfig getNotNullById(@NotNull Long id){
        SysConfig entity = super.getById(id);
        Assert.notNull(entity, "该配置不存在");
        return entity;
    }

    public void getNotNullByParamCode(Long id, SysConfigSaveRequest request){
        SysConfig entity = this.baseMapper.selectOne(Wrappers.<SysConfig>lambdaQuery()
                .eq(SysConfig::getParamCode, request.getParamCode())
                .ne(Objects.nonNull(id), SysConfig::getId, id)
        );
        Assert.isNull(entity, "配置编码已存在");
    }
}