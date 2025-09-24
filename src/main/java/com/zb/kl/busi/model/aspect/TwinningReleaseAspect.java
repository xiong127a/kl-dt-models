package com.zb.kl.busi.model.aspect;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.digital_thread.service.IExecutorService;
import com.zb.kl.busi.model.controller.ModelInformationController;
import com.zb.kl.busi.model.entity.ModelInformation;
import com.zb.kl.busi.model.service.IModelInformationService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtcommons.utils.response.Response;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import jakarta.annotation.Resource;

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
    @Resource
    private PlatformTransactionManager transactionManager;

    //切点入口 Controller包下面所有类的所有方法
    private final String saveOrUpdate = "execution(* com.zb.kl.busi.model.controller.*Controller.save**(..)) && !execution(* com.zb.kl.busi.model.controller.ModelTagController.save**(..))";
    private final String delete = "execution(* com.zb.kl.busi.model.controller.*Controller.delete**(..)) && !execution(* com.zb.kl.busi.model.controller.ModelTagController.delete**(..))";
    //匹配方法上包含此注解的方法
    private final String annotationPointCut = "@annotation(com.platform.Aop.LogAnnotation)";

    @Pointcut(value = saveOrUpdate)
    public void saveOrUpdate() {}

//    @AfterReturning(returning = "response", pointcut = "saveOrUpdate()")
//    public void afterReturningSaveOrUpdate(JoinPoint joinPoint, Object response) {
//        release2(joinPoint, response, false);
//    }

    @Around(value = "saveOrUpdate()")
    @Transactional(rollbackFor = Exception.class)
    public Object aroundSaveOrUpdate(ProceedingJoinPoint joinPoint) throws Throwable {
//        Object savePoint = TransactionAspectSupport.currentTransactionStatus().createSavepoint();
        TransactionStatus transactionStatus = null;
        try {
            log.info("---环绕通知事务开始！---");
            transactionStatus = transactionManager.getTransaction(new DefaultTransactionDefinition());
            System.out.println("--------------- isCompleted:" + transactionStatus.isCompleted() + ", isNewTransaction:" + transactionStatus.isNewTransaction());
            log.info("---环绕通知主业务开始！---");
            Object proceed = joinPoint.proceed();
            log.info("---环绕通知主业务结束！---");
//            log.info("---环绕通知主业务后事务提交开始！---");
//            transactionManager.commit(transactionStatus);
            System.out.println("-------------2-- isCompleted:" + transactionStatus.isCompleted() + ", isNewTransaction:" + transactionStatus.isNewTransaction());
//            log.info("---环绕通知主业务后事务提交结束！---");
            log.info("---环绕通知切面业务开始！---");
            release2(joinPoint, proceed, false);
            log.info("---环绕通知切面业务结束！---");
            return proceed;
        } catch (Throwable throwable) {
            log.info("---环绕通知异常开始！---");
//            TransactionAspectSupport.currentTransactionStatus().rollbackToSavepoint(savePoint);
//            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            try {
                System.out.println("-------------3-- isCompleted:" + transactionStatus.isCompleted() + ", isNewTransaction:" + transactionStatus.isNewTransaction());
                if (transactionStatus != null && transactionStatus.isNewTransaction()
                        && !transactionStatus.isCompleted()) {
                    log.info("---环绕通知异常事务回滚！---");
                    transactionManager.rollback(transactionStatus);
                }
                System.out.println("-------------4-- isCompleted:" + transactionStatus.isCompleted() + ", isNewTransaction:" + transactionStatus.isNewTransaction());
            } catch (Exception e) {
                log.info("---环绕通知异常事务回滚异常！---");
                log.error(e.getMessage());
            }
            log.info("---环绕通知异常结束！---");
            throw new GlobalException(throwable.getMessage());
        } finally {
            log.info("---环绕通知最终开始！---");
            try {
                System.out.println("-------------5-- isCompleted:" + transactionStatus.isCompleted() + ", isNewTransaction:" + transactionStatus.isNewTransaction());
                if (transactionStatus != null && transactionStatus.isNewTransaction()
                        && !transactionStatus.isCompleted()) {
                    //TODO: arms日志输出 堆栈相关信息
                    log.info("---环绕通知最终事务提交！---");
                    transactionManager.commit(transactionStatus);
                }
                System.out.println("-------------6-- isCompleted:" + transactionStatus.isCompleted() + ", isNewTransaction:" + transactionStatus.isNewTransaction());
            } catch (Exception e) {
                log.info("---环绕通知最终事务提交异常！---");
                log.error(e.getMessage());
            }
            log.info("---环绕通知最终结束！---");
        }
    }

    @Before("saveOrUpdate()")
    public void beforeSaveOrUpdate() {
        log.info(" beforeSaveOrUpdate...");
    }

//    @AfterThrowing(pointcut = "saveOrUpdate()", throwing = "e")
//    public void afterThrowingSaveOrUpdate(Exception e) {
//        this.rollback();
//    }

    @Pointcut(value = delete)
    public void delete() {}

    @AfterReturning(returning = "response", pointcut = "delete()")
    public void afterReturningDelete(JoinPoint joinPoint, Object response) {
        TransactionStatus transactionStatus = null;
        try {
            transactionStatus = transactionManager.getTransaction(new DefaultTransactionDefinition());
            this.release2(joinPoint, response, true);
        } catch (Throwable throwable) {
            log.info("---AfterReturning通知异常回滚！---");
            try {
                if (transactionStatus != null && transactionStatus.isNewTransaction()
                        && !transactionStatus.isCompleted()) {
                    transactionManager.rollback(transactionStatus);
                }
            } catch (Exception e) {
                log.error(e.getMessage());
            }
            throw new GlobalException(throwable.getMessage());
        } finally {
            try {
                if (transactionStatus != null && transactionStatus.isNewTransaction()
                        && !transactionStatus.isCompleted()) {
                    //TODO: arms日志输出 堆栈相关信息
                    transactionManager.commit(transactionStatus);
                }
            } catch (Exception e) {
                log.error(e.getMessage());
            }
        }
    }

    @Before("delete()")
    public void beforeDelete() {
        log.info("beforeDelete...");
    }

//    @AfterThrowing(pointcut = "delete()", throwing = "e")
//    public void afterThrowingDelete(Exception e) {
//        this.rollback();
//    }

//    private void rollback() {
//        System.out.println("-----------------------回滚！！！");
//        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
//    }

    /**
     * 孪生体发布
     * @param joinPoint 切入点
     * @param response 方法响应（返回值）
     * @param isDel 当前操作是否是删除    true:删除、false:保存或更新
     */
    public void release2(JoinPoint joinPoint, Object response, boolean isDel) {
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
            String modelId = null;
            if (data instanceof String) {
                String[] split = ((String) data).split(",");
                modelId = split[0];
            } else if (data instanceof JSONObject) {
                modelId = ((JSONObject) data).getString("modelId");
            }


            if (StrUtil.isEmpty(modelId)) {
                log.error("[错误] 孪生体发布切面的返回值未包含孪生体ID.");
                return;
            }

            ModelInformation modelInformation = modelInformationService.getById(modelId);
            if (modelInformation == null) {
                log.error("[错误] 指定发布的模型不存在！");
                throw new GlobalException("[错误] 指定发布的模型不存在！");
            }

            APIResponse<Object> respRelease = modelInformationService.release(modelId);
            if (!ResponseCode.SUCCESS.getCode().equals(respRelease.getCode())) {
                throw new GlobalException(respRelease.getMsg());
            }
            if (!isDel) {
                //Response<Object> objectResponse = executorService.initTwinServiceByTwinCode(modelInformation.getCode());
                //改为调用builder
                Response<Object> objectResponse = executorService.initTwinServiceByTwinCodeV2(modelInformation.getCode());
                if (ResponseCode.SUCCESS.getCode() != objectResponse.getCode()) {
                    log.error("TwinningReleaseAspect.release2:initTwinServiceByTwinCodeV2:{}", "响应结果未成功！");
                    throw new GlobalException(objectResponse.getMessage());
                }
                log.info("TwinningReleaseAspect.release2:initTwinServiceByTwinCodeV2:{}", data);
            }
        }
        log.info("[Method executed] {}", method);
    }
}
