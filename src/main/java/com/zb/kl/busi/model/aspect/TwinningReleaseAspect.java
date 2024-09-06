package com.zb.kl.busi.model.aspect;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.digital_thread.service.IExecutorService;
import com.zb.kl.busi.model.service.IModelInformationService;
import com.zb.kl.common.APIResponse;
import org.aspectj.lang.annotation.*;
import org.checkerframework.checker.units.qual.A;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * .
 *
 * @author qianyue
 * @since 2024-08-28
 */
@Aspect
@Component
public class TwinningReleaseAspect {

    @Resource
    private IModelInformationService modelInformationService;
    @Resource
    private IExecutorService executorService;

    //切点入口 Controller包下面所有类的所有方法
    private final String pointcut = "execution(* com.zb.kl.busi.model.controller.*Controller.save**(..))";
    private final String pointcut2 = "execution(* com.zb.kl.busi.model.controller.*Controller(..))";
    //匹配方法上包含此注解的方法
    private final String annotationPointCut = "@annotation(com.platform.Aop.LogAnnotation)";

    @Pointcut(value = pointcut)
    public void operate() {

    }

    @AfterReturning(returning = "response", pointcut = "operate()")
    public void release(Object response) {
        System.out.println("调用切面发布！！！" + JSONObject.toJSONString(response));
//        APIResponse<Object> respObj = modelInformationService.release("");
//        if (StrUtil.isNotEmpty((String) respObj.getData())) {
//            executorService
//        }
    }

    @Before("operate()")
    public void beforeAdvice() {
        System.out.println("之前 beforeAdvice...");
    }

}
