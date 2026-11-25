package com.grgbanking.wangdao.service.write;

import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.domain.model.UserFavorRel;

/**
 * @author huangliwen
 * @date 2025/6/10 14:03
 * @description:
 */
public interface IUserFavorRelService extends IService<UserFavorRel> {

    /**
     * 根据金句id获取当前用户收藏关系
     * @param sentenceId
     * @return
     */
    UserFavorRel getRelByBizId(Long bizId,Integer classificationType);

    /**
     * 添加收藏关系
     * @param bizId 业务id
     * @param classificationType 分类类型
     * @param userId 用户id
     * @return
     */
     Long addRel(Long bizId,Integer classificationType,Long userId);
}
