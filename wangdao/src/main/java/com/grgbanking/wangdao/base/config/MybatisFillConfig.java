package com.grgbanking.wangdao.base.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.grgbanking.wangdao.base.security.AuthenticationContextHolder;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Mybatis-Plus 参数自动填充配置
 *
 * @author zhuokunteng
 */
@Component
public class MybatisFillConfig implements MetaObjectHandler {

    private static final String CREATE_USER = "createId";
    private static final String CREATE_TIME = "createTime";

    private static final String UPDATE_USER = "updateId";
    private static final String UPDATE_TIME = "updateTime";

    private static final String DELETED = "deleted";
    public static final Long DEFAULT_USERID = 1L;


    @Override
    public void insertFill(MetaObject metaObject) {
        Long id;
        if (Objects.nonNull(AuthenticationContextHolder.getLoginUser())) {
            id = AuthenticationContextHolder.getLoginUser().getUser().getId();
        } else {
            id = DEFAULT_USERID;
        }
        if (Objects.isNull(metaObject.getValue(CREATE_USER))) {
            this.setFieldValByName(CREATE_USER, id, metaObject);
        }
        if (Objects.isNull(metaObject.getValue(UPDATE_USER))) {
            this.setFieldValByName(UPDATE_USER, id, metaObject);
        }
        LocalDateTime now = LocalDateTime.now();
        this.setFieldValByName(CREATE_TIME, now, metaObject);
        this.setFieldValByName(UPDATE_TIME, now, metaObject);
//        this.setFieldValByName(DELETED, false, metaObject);
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        Long id;
        if (Objects.nonNull(AuthenticationContextHolder.getLoginUser())) {
            id = AuthenticationContextHolder.getLoginUser().getUser().getId();
        } else {
            id = DEFAULT_USERID;
        }
        this.setFieldValByName(UPDATE_USER, id, metaObject);
        this.setFieldValByName(UPDATE_TIME, LocalDateTime.now(), metaObject);
    }

}
