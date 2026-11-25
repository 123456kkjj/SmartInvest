package com.grgbanking.wangdao.base.annotation;

import com.grgbanking.wangdao.base.validate.EnumValidator;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

/**
 * 校验枚举类值注解
 *
 * @author ranyao
 * @date 2022/08/21
 **/
@Target({ElementType.PARAMETER, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Repeatable(EnumValue.List.class)
@Constraint(validatedBy = {EnumValidator.class})
public @interface EnumValue {

    /**
     * 枚举类型
     */
    Class<? extends Enum<?>> enumClass();


    /**
     * 枚举中用于校验的属性值
     **/
    String keyColumn();

    /**
     * 只允许填的枚举code值(填了非枚举code值会报错)
     */
    String[] allowedValues() default { };

    /**
     * 不允许填的枚举code值
     */
    String[] notAllowedValues() default { };

    /**
     * 错误消息
     **/
    String message() default "";

    Class<?>[] groups() default { };

    Class<? extends Payload>[] payload() default {};

    @Target({ElementType.PARAMETER, ElementType.FIELD})
    @Retention(RetentionPolicy.RUNTIME)
    public @interface List {
        EnumValue[] value();
    }
}
