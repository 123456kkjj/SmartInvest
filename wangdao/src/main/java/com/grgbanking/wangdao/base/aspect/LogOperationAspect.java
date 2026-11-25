package com.grgbanking.wangdao.base.aspect;

import com.alibaba.fastjson2.JSON;
import com.grgbanking.wangdao.base.annotation.LogOperation;
import com.grgbanking.wangdao.base.constant.DataStatus;
import com.grgbanking.wangdao.base.security.pojo.LoginUser;
import com.grgbanking.wangdao.domain.model.SysLogOperation;
import com.grgbanking.wangdao.service.system.ISysLogOperationService;
import com.grgbanking.wangdao.utils.IpUtils;
import com.grgbanking.wangdao.utils.ServletUtils;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 操作日志，切面处理类
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
@Aspect
@Component
@Slf4j
public class LogOperationAspect {

    @Autowired
    private ISysLogOperationService sysLogOperationService;

    /** 切入点 */
    @Pointcut("@annotation(com.grgbanking.wangdao.base.annotation.LogOperation)")
    public void logPointCut(){}

    /** 通知处理 */
    @Around("logPointCut()")
    public Object around(ProceedingJoinPoint point) throws Throwable{
        long beginTime = System.currentTimeMillis();
        try {
            // 调用目标方法，不写point.proceed()，方法不会调用,将结果返回
            Object result = point.proceed();

            // 计算执行时长
            long time = System.currentTimeMillis() - beginTime;

            // 保存日志
            saveLog(point,time, DataStatus.NORMAL);

            return result;
        } catch (Exception e) {
            // 计算执行时长(毫秒)
            long time = System.currentTimeMillis() - beginTime;
            // 保存日志
            saveLog(point,time, DataStatus.REMOVE);

            throw e;
        }

    }

    // 保存日志
    public void saveLog(ProceedingJoinPoint joinPoint, long time, Short status) throws Exception {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = joinPoint.getTarget().getClass().getDeclaredMethod(signature.getName(),signature.getParameterTypes());
        LogOperation annotation = method.getAnnotation(LogOperation.class);
        // 获取操作日志对象
        Class<SysLogOperation> sysLogOperationClass = SysLogOperation.class;
        SysLogOperation sysLogOperation = sysLogOperationClass.newInstance();
        if (!Objects.isNull(annotation)){
            sysLogOperation.setOperation(annotation.value());
        }
        // 获取当前登录用户
        LoginUser loginUser = (LoginUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        sysLogOperation.setUsername(loginUser.getUser().getUsername());
        sysLogOperation.setRequestTime((int) time);
        sysLogOperation.setStatus(status);
        sysLogOperation.setCreateId(loginUser.getUser().getId());
        sysLogOperation.setUpdateId(loginUser.getUser().getId());
        sysLogOperation.setCreateTime(LocalDateTime.now());
        sysLogOperation.setUpdateTime(LocalDateTime.now());
        HttpServletRequest request = ServletUtils.getRequest();
        sysLogOperation.setIp(IpUtils.getIpAddr(request));
        sysLogOperation.setRequestUri(request.getRequestURI());
        sysLogOperation.setRequestMethod(request.getMethod());

        // 获取参数
        Object[] args = joinPoint.getArgs();
        if (args != null && args.length > 0) {
            String params = JSON.toJSONString(args[0]);
            sysLogOperation.setRequestParams(params);
        }

        // 保存数据
        sysLogOperationService.save(sysLogOperation);

    }


}
