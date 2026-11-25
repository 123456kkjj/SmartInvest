package com.grgbanking.wangdao.service.write.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.grgbanking.wangdao.base.security.AuthenticationContextHolder;
import com.grgbanking.wangdao.domain.model.UserFavorRel;
import com.grgbanking.wangdao.mapper.UserFavorRelMapper;
import com.grgbanking.wangdao.service.write.IUserFavorRelService;
import org.springframework.stereotype.Service;

/**
 * @author huangliwen
 * @date 2025/6/10 14:04
 * @description:
 */
@Service
public class UserFavorRelServiceImpl extends ServiceImpl<UserFavorRelMapper, UserFavorRel> implements IUserFavorRelService {

    @Override
    public UserFavorRel getRelByBizId(Long sentenceId,Integer classificationType) {
        LambdaQueryWrapper<UserFavorRel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserFavorRel::getUserId, AuthenticationContextHolder.getUserId())
                .eq(UserFavorRel::getBizId, sentenceId)
                .eq(UserFavorRel::getClassificationType, classificationType)
                .last("LIMIT 1");
        return this.getOne(queryWrapper);
    }

    @Override
    public Long addRel(Long bizId, Integer classificationType, Long userId) {
        UserFavorRel rel = new UserFavorRel();
        rel.setBizId(bizId);
        rel.setClassificationType(classificationType);
        rel.setUserId(userId);
        this.save(rel);
        return rel.getId();
    }
}
