package com.grgbanking.wangdao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.grgbanking.wangdao.domain.model.AppRecommendQuestion;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.stream.Collectors;

@Mapper
public interface AppRecommendQuestionMapper extends BaseMapper<AppRecommendQuestion> {

    default List<String> selectByConfigId(Long configId) {
        List<AppRecommendQuestion> list = selectList(Wrappers.<AppRecommendQuestion>lambdaQuery().eq(AppRecommendQuestion::getConfigId, configId));
        return list.stream().map(AppRecommendQuestion::getQuestion).collect(Collectors.toList());
    }

    default void deleteByConfigId(Long configId) {
        delete(
                Wrappers.<AppRecommendQuestion>lambdaQuery()
                        .eq(AppRecommendQuestion::getConfigId, configId)
        );
    }
}

