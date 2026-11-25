package com.grgbanking.wangdao.service.write.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.grgbanking.wangdao.base.exception.BaseException;
import com.grgbanking.wangdao.domain.model.SentenceClassificationRel;
import com.grgbanking.wangdao.domain.model.TemplateClassificationRel;
import com.grgbanking.wangdao.domain.model.WriteClassification;
import com.grgbanking.wangdao.mapper.TemplateClassificationRelMapper;
import com.grgbanking.wangdao.service.write.ITemplateClassificationRelService;
import com.grgbanking.wangdao.service.write.IWriteClassificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author huangliwen
 * @date 2025/7/14 13:33
 * @description:
 */

@Service
@RequiredArgsConstructor
public class TemplateClassificationRelServiceImpl extends ServiceImpl<TemplateClassificationRelMapper, TemplateClassificationRel>
        implements ITemplateClassificationRelService {

    private final IWriteClassificationService classificationService;

    @Override
    public void deleteByClassificationId(Long classificationId) {
        LambdaQueryWrapper<TemplateClassificationRel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TemplateClassificationRel::getSubClassificationId, classificationId);
        this.remove(queryWrapper);
    }

    @Override
    public void deleteByTemplateId(Long templateId) {
        LambdaQueryWrapper<TemplateClassificationRel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TemplateClassificationRel::getTemplateId, templateId);
        this.remove(queryWrapper);
    }

    @Override
    public List<TemplateClassificationRel> getRelByClassficationIds(List<Long> subClassificationIds) {
        LambdaQueryWrapper<TemplateClassificationRel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(CollectionUtil.isNotEmpty(subClassificationIds), TemplateClassificationRel::getSubClassificationId, subClassificationIds);
        return this.list(queryWrapper);
    }

    @Override
    public void checkCountBySubClassificationIds(List<Long> subClassificationId,Long currentTemplateId) {
        if(CollectionUtil.isEmpty(subClassificationId)){
            return;
        }
        LambdaQueryWrapper<TemplateClassificationRel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(TemplateClassificationRel::getSubClassificationId, subClassificationId);
        if(currentTemplateId != null && currentTemplateId > 0) {
            queryWrapper.ne(TemplateClassificationRel::getTemplateId, currentTemplateId);
        }
        List<TemplateClassificationRel> records = this.list(queryWrapper);
        // 统计每个 subClassificationId 出现的次数
        Map<Long, Long> countMap = records.stream()
                .collect(Collectors.groupingBy(TemplateClassificationRel::getSubClassificationId, Collectors.counting()));

        for(Long id : subClassificationId){
            Long count = countMap.getOrDefault(id, 0L);
            if(count + 1 > 3){
                WriteClassification classification = classificationService.getById(id);
                throw new BaseException("分类[" + classification.getClassificationName() + "]下已有3条及以上模板关联, 无法继续关联");
            }
        }


    }

    @Override
    public void removeBatchByTemplateIds(List<Long> ids) {
        if(CollectionUtil.isEmpty(ids)){
            return;
        }
        LambdaQueryWrapper<TemplateClassificationRel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(TemplateClassificationRel::getTemplateId, ids);
        this.remove(queryWrapper);
    }

}
