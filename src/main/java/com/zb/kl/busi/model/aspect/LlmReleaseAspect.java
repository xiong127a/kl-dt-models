package com.zb.kl.busi.model.aspect;

import com.zb.kl.busi.llm.controller.LlmModelInformationController;
import com.zb.kl.busi.llm.service.ILlmModelInformationService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtmetadata.types.AspectType;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;

/**
 * LLM模型变更触发此切面执行发布或删除
 *
 *
 * @author qianyue
 * @since 2024-08-28
 */
@Slf4j
@Aspect
@Component
public class LlmReleaseAspect extends BaseReleaseAspect {

    @Resource
    private ILlmModelInformationService modelInformationService;

    // 切点
    private final String saveOrUpdate = "execution(* com.zb.kl.busi.llm.controller.*Controller.save**(..))";
    private final String delete = "execution(* com.zb.kl.busi.llm.controller.*Controller.delete**(..))";


    @Pointcut(value = saveOrUpdate)
    public void saveOrUpdate() {}

    @Around(value = "saveOrUpdate()")
    @Transactional(rollbackFor = Exception.class)
    public Object aroundSaveOrUpdate(ProceedingJoinPoint joinPoint) throws Throwable {
        return super.aroundSaveOrUpdate(joinPoint);
    }


    @Pointcut(value = delete)
    public void delete() {}

    @AfterReturning(returning = "response", pointcut = "delete()")
    public void afterReturningDelete(JoinPoint joinPoint, Object response) {
        super.afterReturningDelete(joinPoint, response);
    }


    @Override
    protected APIResponse<Object> release(String modelId) {
        return modelInformationService.release(modelId);
    }

    @Override
    protected String getType() {
        return AspectType.LLM.getName();
    }

    @Override
    protected Class<?> getMainControllerClass() {
        return LlmModelInformationController.class;
    }
}
