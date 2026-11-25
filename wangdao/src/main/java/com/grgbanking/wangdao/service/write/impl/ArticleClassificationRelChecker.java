package com.grgbanking.wangdao.service.write.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.grgbanking.wangdao.domain.model.WriteArticle;
import com.grgbanking.wangdao.domain.model.WriteTemplate;
import com.grgbanking.wangdao.mapper.WriteArticleMapper;
import com.grgbanking.wangdao.mapper.WriteTemplateMapper;
import com.grgbanking.wangdao.service.write.ClassificationRelChecker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * @author huangliwen
 * @date 2025/6/18 10:28
 * @description: 文章分类关系检查器
 */
@Service
@RequiredArgsConstructor
public class ArticleClassificationRelChecker implements ClassificationRelChecker {

    private final WriteArticleMapper articleMapper;


    @Override
    public boolean isClassificationRel(Long subClassificationId) {
        LambdaQueryWrapper<WriteArticle> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WriteArticle::getSubClassificationId, subClassificationId)
                .last("LIMIT 1");
        return articleMapper.selectCount(queryWrapper) > 0;
    }

    @Override
    public String getRefType() {
        return "范文";
    }

    @Override
    public void deleteClassificationRel(Long subClassificationId) {
        LambdaQueryWrapper<WriteArticle> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WriteArticle::getSubClassificationId, subClassificationId);
        articleMapper.delete(queryWrapper);
    }
}
