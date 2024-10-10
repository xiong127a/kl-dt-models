package com.zb.kl.busi.model.aspect;

import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.digital_thread.service.IExecutorService;
import com.zb.kl.busi.model.controller.ModelInformationController;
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
    private final String saveOrUpdate = "execution(* com.zb.kl.busi.model.controller.*Controller.save**(..))";
    private final String delete = "execution(* com.zb.kl.busi.model.controller.*Controller.delete**(..))";
    //匹配方法上包含此注解的方法
    private final String annotationPointCut = "@annotation(com.platform.Aop.LogAnnotation)";

    @Pointcut(value = saveOrUpdate)
    public void saveOrUpdate() {}

    @AfterReturning(returning = "response", pointcut = "saveOrUpdate()")
    public void afterReturningSaveOrUpdate(JoinPoint joinPoint, Object response) {
        release2(joinPoint, response, false);
    }

    @Before("saveOrUpdate()")
    public void beforeSaveOrUpdate() {
        log.info(" beforeSaveOrUpdate...");
    }

    @Pointcut(value = delete)
    public void delete() {}

    @AfterReturning(returning = "response", pointcut = "delete()")
    public void afterReturningDelete(JoinPoint joinPoint, Object response) {
        this.release2(joinPoint, response, true);
    }

    @Before("delete()")
    public void beforeDelete() {
        log.info("beforeDelete...");
    }

    /**
     * 孪生体发布
     * @param joinPoint 切入点
     * @param response 方法响应（返回值）
     * @param isDel 当前操作是否是删除    true:删除、false:保存或更新
     */
    private void release2(JoinPoint joinPoint, Object response, boolean isDel) {
        String respString = JSONObject.toJSONString(response);
        String method = joinPoint.getTarget() + joinPoint.getSignature().getName();
        log.info("[Method execution] {}:{}", method, respString);
        if (method.contains(ModelInformationController.class.getSimpleName()) && method.contains("delete")) {
            // 排除掉孪生体模型删除
            return;
        }
        APIResponse<Object> respParam = JSONObject.parseObject(respString, APIResponse.class);
        if (ResponseCode.SUCCESS.getCode().equals(respParam.getCode())) {
            Object data = respParam.getData();
            if (data == null) {
                log.error("孪生体发布切面的返回值未包含孪生体ID.");
                return;
            }
            String modelId = (String) data;
            APIResponse<Object> respRelease = modelInformationService.release(modelId);
            ModelInformation modelInformation = modelInformationService.getById(modelId);
            if (!isDel) {
                executorService.initTwinServiceByTwinCode(modelInformation.getCode());
                log.info("TwinningReleaseAspect.release2:initTwinServiceByTwinCode:{}", data);
            }
        }
        log.info("[Method executed] {}", method);
    }
}
