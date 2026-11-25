package com.grgbanking.wangdao.service.write.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.grgbanking.wangdao.domain.model.SentenceClassificationRel;
import com.grgbanking.wangdao.mapper.SentenceClassificationRelMapper;
import com.grgbanking.wangdao.service.write.ClassificationRelChecker;
import com.grgbanking.wangdao.service.write.ISentenceClassificationRelService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * @author huangliwen
 * @date 2025/7/10 10:05
 * @description: 金句分类关系检查器
 */

@Service
@RequiredArgsConstructor
public class SentenceClassificationRelChecker implements ClassificationRelChecker {


    private final SentenceClassificationRelMapper relMapper;


    @Override
    public boolean isClassificationRel(Long subClassificationId) {
        LambdaQueryWrapper<SentenceClassificationRel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SentenceClassificationRel::getSubClassificationId, subClassificationId)
                .last("LIMIT 1");
        return relMapper.selectCount(queryWrapper) > 0;
    }

    @Override
    public String getRefType() {
        return "金句";
    }

    @Override
    public void deleteClassificationRel(Long subClassificationId) {

    }
}
