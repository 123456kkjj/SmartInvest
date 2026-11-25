package com.grgbanking.wangdao.service.write.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.grgbanking.wangdao.domain.model.SentenceClassificationRel;
import com.grgbanking.wangdao.mapper.SentenceClassificationRelMapper;
import com.grgbanking.wangdao.service.write.ISentenceClassificationRelService;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * @author huangliwen
 * @date 2025/6/4 8:39
 * @description:
 */

@Service
public class SentenceClassificationRelServiceImpl extends ServiceImpl<SentenceClassificationRelMapper, SentenceClassificationRel>
    implements ISentenceClassificationRelService {

    @Override
    public void deleteByClassificationId(Long classificationId) {
        LambdaQueryWrapper<SentenceClassificationRel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SentenceClassificationRel::getSubClassificationId, classificationId);
        this.remove(queryWrapper);
    }

    @Override
    public void deleteBySentenceId(Long sentenceId) {
        LambdaQueryWrapper<SentenceClassificationRel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SentenceClassificationRel::getSentenceId, sentenceId);
        this.remove(queryWrapper);
    }

    @Override
    public List<SentenceClassificationRel> getRelByClassficationIds(List<Long> subClassificationIds) {
        LambdaQueryWrapper<SentenceClassificationRel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(CollectionUtil.isNotEmpty(subClassificationIds), SentenceClassificationRel::getSubClassificationId, subClassificationIds);
        return this.list(queryWrapper);
    }

    @Override
    public void deleteBySentenceIds(List<Long> ids) {
        LambdaQueryWrapper<SentenceClassificationRel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(CollectionUtil.isNotEmpty(ids), SentenceClassificationRel::getSentenceId, ids);
        this.remove(queryWrapper);
    }

    
}
