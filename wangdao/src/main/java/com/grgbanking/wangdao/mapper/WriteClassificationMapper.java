package com.grgbanking.wangdao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.grgbanking.wangdao.domain.model.WriteClassification;
import com.grgbanking.wangdao.domain.param.write.calssification.WriteClassificationResponse;

/**
 * @author huangliwen
 * @date 2025/6/3 14:48
 * @description:
 */
public interface WriteClassificationMapper extends BaseMapper<WriteClassification> {

    IPage<WriteClassificationResponse> queryPage(IPage<WriteClassificationResponse> page,Integer classificationType);

}
