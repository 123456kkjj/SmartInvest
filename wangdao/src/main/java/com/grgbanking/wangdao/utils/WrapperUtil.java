package com.grgbanking.wangdao.utils;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import java.util.Objects;

public class WrapperUtil {
 
    public static <T> QueryWrapper<T> createQueryWrapper(T entity) {
        QueryWrapper<T> queryWrapper = new QueryWrapper<>();
        try {
            for (java.lang.reflect.Field field : entity.getClass().getDeclaredFields()) {
                field.setAccessible(true); // 设置私有属性可访问
                Object value = field.get(entity);
                if (Objects.nonNull(value)) {
                    queryWrapper.eq(true, StrUtil.toUnderlineCase(field.getName()), value);
                }
            }
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
        return queryWrapper;
    }

}