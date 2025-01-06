//package com.zb.kl.busi.model.aspect;
//
//import com.alibaba.fastjson.JSONObject;
//import com.zb.kl.busi.aspectmodel.controller.AspectModelInformationController;
//import com.zb.kl.busi.table.controller.TableModelInformationController;
//import com.zb.kl.busi.table.service.ITableModelInformationService;
//import com.zb.kl.common.APIResponse;
//import com.zb.kl.common.ResponseCode;
//import com.zb.kl.exception.GlobalException;
//import lombok.extern.slf4j.Slf4j;
//import org.aspectj.lang.JoinPoint;
//import org.aspectj.lang.ProceedingJoinPoint;
//import org.aspectj.lang.annotation.*;
//import org.springframework.stereotype.Component;
//import org.springframework.transaction.PlatformTransactionManager;
//import org.springframework.transaction.TransactionStatus;
//import org.springframework.transaction.annotation.Transactional;
//import org.springframework.transaction.support.DefaultTransactionDefinition;
//
//import javax.annotation.Resource;
//
///**
// * 数字模型变更触发此切面执行发布或删除
// *
// *
// * @author qianyue
// * @since 2024-08-28
// */
//@Slf4j
//@Aspect
//@Component
//public class DataTableReleaseAspect {
//
//    @Resource
//    private ITableModelInformationService modelInformationService;
//    @Resource
//    private PlatformTransactionManager transactionManager;
//
//    // 切点
//    private final String saveOrUpdate = "execution(* com.zb.kl.busi.table.controller.*Controller.save**(..))";
//    private final String delete = "execution(* com.zb.kl.busi.table.controller.*Controller.delete**(..))";
//    // 匹配方法上包含此注解的方法
//    private final String annotationPointCut = "@annotation(com.platform.Aop.LogAnnotation)";
//
//    @Pointcut(value = saveOrUpdate)
//    public void saveOrUpdate() {}
//
////    @AfterReturning(returning = "response", pointcut = "saveOrUpdate()")
////    public void afterReturningSaveOrUpdate(JoinPoint joinPoint, Object response) {
////        release2(joinPoint, response, false);
////    }
//
//    @Around(value = "saveOrUpdate()")
//    @Transactional(rollbackFor = Exception.class)
//    public Object aroundSaveOrUpdate(ProceedingJoinPoint joinPoint) throws Throwable {
//        log.info("---------数字模型环绕通知---------");
//        TransactionStatus transactionStatus = null;
//        try {
//            log.info("---环绕通知事务开始！---");
//            transactionStatus = transactionManager.getTransaction(new DefaultTransactionDefinition());
//            System.out.println("--------------- isCompleted:" + transactionStatus.isCompleted() + ", isNewTransaction:" + transactionStatus.isNewTransaction());
//            log.info("---环绕通知主业务开始！---");
//            Object proceed = joinPoint.proceed();
//            log.info("---环绕通知主业务结束！---");
//            System.out.println("-------------2-- isCompleted:" + transactionStatus.isCompleted() + ", isNewTransaction:" + transactionStatus.isNewTransaction());
//            log.info("---环绕通知切面业务开始！---");
//            release2(joinPoint, proceed);
//            log.info("---环绕通知切面业务结束！---");
//            return proceed;
//        } catch (Throwable throwable) {
//            log.info("---环绕通知异常开始！---");
//            try {
//                System.out.println("-------------3-- isCompleted:" + transactionStatus.isCompleted() + ", isNewTransaction:" + transactionStatus.isNewTransaction());
//                if (transactionStatus != null && transactionStatus.isNewTransaction()
//                        && !transactionStatus.isCompleted()) {
//                    log.info("---环绕通知异常事务回滚！---");
//                    transactionManager.rollback(transactionStatus);
//                }
//                System.out.println("-------------4-- isCompleted:" + transactionStatus.isCompleted() + ", isNewTransaction:" + transactionStatus.isNewTransaction());
//            } catch (Exception e) {
//                log.info("---环绕通知异常事务回滚异常！---");
//                log.error(e.getMessage());
//            }
//            log.info("---环绕通知异常结束！---");
//            throw new GlobalException(throwable.getMessage());
//        } finally {
//            log.info("---环绕通知最终开始！---");
//            try {
//                System.out.println("-------------5-- isCompleted:" + transactionStatus.isCompleted() + ", isNewTransaction:" + transactionStatus.isNewTransaction());
//                if (transactionStatus != null && transactionStatus.isNewTransaction()
//                        && !transactionStatus.isCompleted()) {
//                    //TODO: arms日志输出 堆栈相关信息
//                    log.info("---环绕通知最终事务提交！---");
//                    transactionManager.commit(transactionStatus);
//                }
//                System.out.println("-------------6-- isCompleted:" + transactionStatus.isCompleted() + ", isNewTransaction:" + transactionStatus.isNewTransaction());
//            } catch (Exception e) {
//                log.info("---环绕通知最终事务提交异常！---");
//                log.error(e.getMessage());
//            }
//            log.info("---环绕通知最终结束！---");
//        }
//    }
//
//    @Before("saveOrUpdate()")
//    public void beforeSaveOrUpdate() {
//        log.info(" beforeSaveOrUpdate...");
//    }
//
////    @AfterThrowing(pointcut = "saveOrUpdate()", throwing = "e")
////    public void afterThrowingSaveOrUpdate(Exception e) {
////        this.rollback();
////    }
//
//    @Pointcut(value = delete)
//    public void delete() {}
//
//    @AfterReturning(returning = "response", pointcut = "delete()")
//    public void afterReturningDelete(JoinPoint joinPoint, Object response) {
//        TransactionStatus transactionStatus = null;
//        try {
//            transactionStatus = transactionManager.getTransaction(new DefaultTransactionDefinition());
//            this.release2(joinPoint, response);
//        } catch (Throwable throwable) {
//            log.info("---AfterReturning通知异常回滚！---");
//            try {
//                if (transactionStatus != null && transactionStatus.isNewTransaction()
//                        && !transactionStatus.isCompleted()) {
//                    transactionManager.rollback(transactionStatus);
//                }
//            } catch (Exception e) {
//                log.error(e.getMessage());
//            }
//            throw new GlobalException(throwable.getMessage());
//        } finally {
//            try {
//                if (transactionStatus != null && transactionStatus.isNewTransaction()
//                        && !transactionStatus.isCompleted()) {
//                    //TODO: arms日志输出 堆栈相关信息
//                    transactionManager.commit(transactionStatus);
//                }
//            } catch (Exception e) {
//                log.error(e.getMessage());
//            }
//        }
//    }
//
//    @Before("delete()")
//    public void beforeDelete() {
//        log.info("beforeDelete...");
//    }
//
////    @AfterThrowing(pointcut = "delete()", throwing = "e")
////    public void afterThrowingDelete(Exception e) {
////        this.rollback();
////    }
//
////    private void rollback() {
////        System.out.println("-----------------------回滚！！！");
////        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
////    }
//
//    /**
//     * 数字模型发布
//     * @param joinPoint 切入点
//     * @param response 方法响应（返回值）
//     */
//    public void release2(JoinPoint joinPoint, Object response) {
//        String respString = JSONObject.toJSONString(response);
//        String method = joinPoint.getTarget() + joinPoint.getSignature().getName();
//        log.info("[Method execution] {}:{}", method, respString);
//        if (method.contains(TableModelInformationController.class.getSimpleName()) && method.contains("delete")) {
//            // 排除掉数字模型删除
//            return;
//        }
//        APIResponse<Object> respParam = JSONObject.parseObject(respString, APIResponse.class);
//        if (ResponseCode.SUCCESS.getCode().equals(respParam.getCode())) {
//            Object data = respParam.getData();
//            if (data == null) {
//                log.error("数据表模型发布切面的返回值未包含数字模型id.");
//                return;
//            }
//            String modelId = (String) data;
//            APIResponse<Object> respRelease = modelInformationService.release(modelId);
//            if (!ResponseCode.SUCCESS.getCode().equals(respRelease.getCode())) {
//                throw new GlobalException(respRelease.getMsg());
//            }
//        }
//        log.info("[Method executed] {}", method);
//    }
//}
