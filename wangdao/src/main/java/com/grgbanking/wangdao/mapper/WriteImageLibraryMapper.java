package com.grgbanking.wangdao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.grgbanking.wangdao.domain.model.WriteImageLibrary;

import java.util.Collection;
import java.util.Objects;

/**
 * 图片库 Mapper
 */
public interface WriteImageLibraryMapper extends BaseMapper<WriteImageLibrary> {

    default long countByName(String name, Long excludeId, Long userId) {
        return this.selectCount(Wrappers.<WriteImageLibrary>lambdaQuery()
                .eq(WriteImageLibrary::getLibraryName, name)
                .eq(Objects.nonNull(userId), WriteImageLibrary::getCreateId, userId)
                .ne(Objects.nonNull(excludeId), WriteImageLibrary::getId, excludeId)
        );
    }

    default long countByIdsAndUser(Collection<Long> ids, Long userId) {
        return this.selectCount(Wrappers.<WriteImageLibrary>lambdaQuery()
                .in(WriteImageLibrary::getId, ids)
                .eq(WriteImageLibrary::getCreateId, userId)
        );
    }
}