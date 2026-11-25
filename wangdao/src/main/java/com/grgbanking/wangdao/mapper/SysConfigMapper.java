package com.grgbanking.wangdao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.grgbanking.wangdao.domain.model.SysConfig;

import java.util.Optional;

/**
 * @author lijiheng
 */
public interface SysConfigMapper extends BaseMapper<SysConfig> {

    default String getValueByCode(String code) {
        return Optional.ofNullable(this.selectOne(Wrappers.<SysConfig>lambdaQuery()
                .eq(SysConfig::getParamCode, code))).orElse(new SysConfig()).getParamValue();
    }

}