package com.zb.kl.busi.model.aspect;

import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.digital_thread.service.IExecutorService;
import com.zb.kl.busi.model.entity.ModelInformation;
import com.zb.kl.busi.model.service.IModelInformationService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.ResponseCode;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * .
 *
 * @author qianyue
 * @since 2024-08-28
 */
@Slf4j
@Aspect
@Component
public class TwinningReleaseAspect {

    @Resource
    private IModelInformationService modelInformationService;
    @Resource
    private IExecutorService executorService;

    //切点入口 Controller包下面所有类的所有方法
    private final String pointcut = "execution(* com.zb.kl.busi.model.controller.*Controller.save**(..))";
    private final String pointcut2 = "execution(* com.zb.kl.busi.model.controller.*Controller.save**(..))";
    //匹配方法上包含此注解的方法
    private final String annotationPointCut = "@annotation(com.platform.Aop.LogAnnotation)";

    @Pointcut(value = pointcut)
    public void operate() {

    }

    @AfterReturning(returning = "response", pointcut = "operate()")
    public void release(JoinPoint joinPoint, Object response) {
        String respString = JSONObject.toJSONString(response);
        String method = joinPoint.getTarget() + joinPoint.getSignature().getName();
        log.info("[Method execution] {}:{}", method, respString);
        APIResponse<Object> respParam = JSONObject.parseObject(respString, APIResponse.class);
        if (ResponseCode.SUCCESS.getCode().equals(respParam.getCode())) {
            Object data = respParam.getData();
            if (data == null) {
                log.error("新增或编辑接口返回值未包含孪生体ID.");
                return;
            }
            String modelId = (String) data;
            APIResponse<Object> respRelease = modelInformationService.release(modelId);
            ModelInformation modelInformation = modelInformationService.getById(modelId);
            executorService.initTwinServiceByTwinCode(modelInformation.getCode());
            log.info("TwinningReleaseAspect.release:initTwinServiceByTwinCode:{}", data);
        }
        log.info("[Method executed] {}", method);
    }

    @Before("operate()")
    public void beforeAdvice() {
        System.out.println("之前 beforeAdvice...");
    }

}
