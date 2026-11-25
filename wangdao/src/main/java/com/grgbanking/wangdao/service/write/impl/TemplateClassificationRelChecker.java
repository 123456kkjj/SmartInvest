package com.grgbanking.wangdao.service.write.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.grgbanking.wangdao.domain.model.TemplateClassificationRel;
import com.grgbanking.wangdao.domain.model.WriteTemplate;
import com.grgbanking.wangdao.mapper.TemplateClassificationRelMapper;
import com.grgbanking.wangdao.mapper.WriteTemplateMapper;
import com.grgbanking.wangdao.service.write.ClassificationRelChecker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * @author huangliwen
 * @date 2025/6/18 10:31
 * @description:  模板分类关系检查器
 */
@Service
@RequiredArgsConstructor
public class TemplateClassificationRelChecker implements ClassificationRelChecker {

    private final WriteTemplateMapper templateMapper;

    private final TemplateClassificationRelMapper relMapper;

    @Override
    public boolean isClassificationRel(Long subClassificationId) {
        LambdaQueryWrapper<TemplateClassificationRel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TemplateClassificationRel::getSubClassificationId, subClassificationId)
                .last("LIMIT 1");
        return relMapper.selectCount(queryWrapper) > 0;
    }

    @Override
    public String getRefType() {
        return "模板";
    }

    @Override
    public void deleteClassificationRel(Long subClassificationId) {

    }


}
