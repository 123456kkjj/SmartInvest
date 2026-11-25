package com.grgbanking.wangdao.utils;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.grgbanking.wangdao.base.exception.BaseException;
import org.hibernate.validator.HibernateValidator;

import javax.validation.*;
import javax.validation.executable.ExecutableValidator;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Description TODO
 * @Author ranyao
 * @Date 2022-08-22 10:46
 */
public class EnumValidatorUtils {
    /**
     * 验证器工程
     */
    private static ValidatorFactory factory;
    /**
     * 对象验证器
     */
    public static Validator validator;
    /**
     * 方法验证器
     */
    public static ExecutableValidator executableValidator;

    static {
        initValidator();
        clean();
    }

    /**
     * @Author ranyao
     * @Description 初始化ValidatorFactory和Validator
     * @Date 2021/9/21
     **/
    public static void initValidator() {
        factory = Validation.byProvider(HibernateValidator.class)
                .configure()
                .failFast(true)
                .buildValidatorFactory();
        validator = factory.getValidator();
    }

    /**
     * @Author ranyao
     * @Description 初始化ValidatorFactory和ExecutableValidator
     * @Date 2021/9/21
     **/
    public static void initExecutableValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        executableValidator = factory.getValidator().forExecutables();
    }

    /**
     * @Author ranyao
     * @Description 关闭ValidatorFactory工厂
     * @Date 2021/9/21
     **/
    public static void clean() {
        factory.close();
    }

    /**
     * @Author ranyao
     * @Description 对类中的某方法参数校验
     * @Date 2021/9/21
     **/
    public static<T> Set<ConstraintViolation<T>> validMethod(T t, Method method, Object[] parameterValues){
        return executableValidator.validateParameters(t, method, parameterValues);
    }

    /**
     * 校验对象
     *
     * @Param [object：待检验对象, groups：对象分组]
     * @return void
     * @Author ranyao
     * @Date 2021/10/25
     **/
    public static void validateObject(Object object, Class<?>... groups) {
        Set<ConstraintViolation<Object>> constraintViolations = validator.validate(object, groups);
        if(CollectionUtil.isNotEmpty(constraintViolations)){
            String errorMsg = StrUtil.format("对象{}校验异常：{}", object.getClass().getSimpleName(), getErrorMsg(constraintViolations));
            throw new BaseException(errorMsg);
        }

    }

    /**
     * 校验对象列表
     *
     * @param objectList 待校验对象列表
     * @param groups 校验分组
     * @date 2022/1/8
     **/
    public static void validateObjectList(List<Object> objectList, Class<?>... groups) {
        for (Object o : objectList) {
            validateObject(o, groups);
        }
    }

    /**
     * 校验填入值是否合法
     * 目前用于：DictValidator、EnumValidator
     *
     * @param allowedValues 允许填入值数组(在codeValues再)
     * @param notAllowedValues 不允许填入值数组
     * @param value 当前填入值须校验的值
     * @return String
     * @author ranyao
     * @date 2022/01/29
     **/
    public static String validateValues(String[]  allowedValues, String[] notAllowedValues, Object value) {
        // notAllowedValues存在情况
        if (notAllowedValues != null && notAllowedValues.length > 0) {
            List<String> notAllowedList = Arrays.asList(notAllowedValues);
            if (notAllowedList.contains(String.valueOf(value))) {
                return StrUtil.format("不能填写以下值{}", notAllowedList);
            }
        }

        // allowedValues存在情况
        if (allowedValues != null && allowedValues.length > 0) {
            List<String> allowedList = Arrays.asList(allowedValues);
            if (!allowedList.contains(String.valueOf(value))) {
                return StrUtil.format("可填值只能为{}", Arrays.toString(allowedValues));
            }
        }
        return "";
    }

    /**
     * 校验填入值是否合法
     * 目前用于：DictValidator、EnumValidator
     *
     * @param allowedValues 允许填入值数组(在codeValues再)
     * @param notAllowedValues 不允许填入值数组
     * @param value 当前填入值须校验的值
     * @param codeValues 默认可填值
     * @return String
     * @author ranyao
     * @date 2021/11/18
     **/
    public static String validateValues(String[]  allowedValues, String[] notAllowedValues,
                                        Object value, List<Object> codeValues) {
        // notAllowedValues存在情况
        if(notAllowedValues != null && notAllowedValues.length > 0){
            List<String> notAllowedList = Arrays.asList(notAllowedValues);
            codeValues.removeAll(notAllowedList);
            if(notAllowedList.contains(String.valueOf(value))){
                return StrUtil.format("不能填写以下值{}", notAllowedList);
            }
        }

        // allowedValues存在情况
        if(allowedValues != null && allowedValues.length > 0){
            List<String> allowedList = Arrays.asList(allowedValues);
            // 将codeValues统一转成String
            List<String> stringCodeValues = codeValues.stream().map(String::valueOf).collect(Collectors.toList());
            if(!stringCodeValues.containsAll(allowedList)){
                // @VerifyEnum填入allowedValues存在非枚举code值
                throw new RuntimeException("填入allowedValues存在非允许值");
            }else{
                if(allowedList.contains(String.valueOf(value))){
                    return "";
                }else{
                    return StrUtil.format("可填值只能为{}", Arrays.toString(allowedValues));
                }
            }
        }

        // 校验字段值是否是字典允许数据
        if(codeValues.contains(value)){
            return "";
        }else{
            // 重置错误提示
            return StrUtil.format("可填值只能为{}", codeValues);
        }
    }

    /**
     * 获取校验错误消息
     * @param c
     * @return
     */
    public static String getErrorMsg(Set<ConstraintViolation<Object>> c){
        StringBuffer msg = new StringBuffer();
        if (CollectionUtil.isNotEmpty(c)){
            for (ConstraintViolation<Object> constraintViolation : c) {
                String itemMessage = constraintViolation.getMessage();
                String itemName = constraintViolation.getPropertyPath().toString();
                msg.append("字段<").append(itemName).append(">--").append(itemMessage).append("。");
            }
        }
        return msg.toString();
    }

    /**
     * 拼装单个对象校验信息
     *
     * @Param [s, c]
     * @return void
     * @Author ranyao
     * @Date 2021/10/25
     **/
    public static void getOneInfo(StringBuffer s, Set<ConstraintViolation<Object>> c){
        if (CollectionUtil.isNotEmpty(c)){
            s.append("{ ");
            for (ConstraintViolation<Object> constraintViolation : c) {
                String itemMessage = constraintViolation.getMessage();
                String itemName = constraintViolation.getPropertyPath().toString();
                s.append("字段<" + itemName + "> :" + itemMessage + "。");
            }
            s.append(" }");
        }
    }

    /**
     * 拼装多个对象校验信息
     *
     * @Param [s, collect]
     * @return void
     * @Author ranyao
     * @Date 2021/10/25
     **/
    public static void getListInfo(StringBuffer s, List<Set<ConstraintViolation<Object>>> collect){
        for (int i = 0; i < collect.size(); i++) {
            Set<ConstraintViolation<Object>> constraintViolations = collect.get(i);
            if (CollectionUtil.isNotEmpty(constraintViolations)){
                s.append("[ " + "列表第["+ i + "]项校验不通过:");
                getOneInfo(s, constraintViolations);
                s.append(" ]");
            }
        }
    }

    /**
     * 注解校验,获取处理校验结果
     *
     * @param errorMsg 错误信息
     * @param context 校验上下文
     * @return boolean
     * @author ranyao
     * @date 2021/10/29
     **/
    public static boolean getResult(String errorMsg, ConstraintValidatorContext context){
        if(StrUtil.isNotBlank(errorMsg)){
            // 重置错误提示
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(errorMsg)
                    .addConstraintViolation();
            return false;
        }
        return true;
    }
}
