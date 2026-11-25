package com.grgbanking.wangdao.base.validate;

import cn.hutool.core.util.EnumUtil;
import cn.hutool.core.util.ReflectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.grgbanking.wangdao.base.annotation.EnumValue;
import com.grgbanking.wangdao.utils.EnumValidatorUtils;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.List;

/**
 * @Description 注解@VerifyEnum 处理逻辑方法
 * @Author ranyao
 * @Date 2022-08-22 10:50
 */
public class EnumValidator implements ConstraintValidator<EnumValue, Object> {

    private Class<? extends Enum<?>> enumClass;

    private String[]  allowedValues;

    private String[]  notAllowedValues;

    private String keyColumn;

    private String message;


    @Override
    public void initialize(EnumValue constraintAnnotation) {
        enumClass = constraintAnnotation.enumClass();
        allowedValues = constraintAnnotation.allowedValues();
        notAllowedValues = constraintAnnotation.notAllowedValues();
        keyColumn = constraintAnnotation.keyColumn();
        message = constraintAnnotation.message();
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if(value != null){
            // 校验enumClass中是否存在keyColumn字段
            if(!ReflectUtil.hasField(enumClass, keyColumn)){
                throw new RuntimeException(StrUtil.format("EnumValidator：<{}>中不存在填入的<{}>字段", enumClass.getSimpleName(), keyColumn));
            }
            // 获取所有该枚举的指定字段的值列表
            List<Object> codeValues = EnumUtil.getFieldValues(enumClass, keyColumn);

            String validateValueMsg = EnumValidatorUtils.validateValues(allowedValues, notAllowedValues, value, codeValues);
            if (StringUtils.isNotBlank(message)) {
                validateValueMsg = message + validateValueMsg;
            }
            if(StrUtil.isNotBlank(validateValueMsg)){
                return EnumValidatorUtils.getResult(validateValueMsg, context);
            }else{
                return true;
            }
        }
        return true;
    }
}
