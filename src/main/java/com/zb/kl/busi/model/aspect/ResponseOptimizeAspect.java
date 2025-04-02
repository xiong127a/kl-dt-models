package com.zb.kl.busi.model.aspect;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.norinrd.interfaces.api.CommonInterface;
import com.norinrd.interfaces.dto.UserDto;
import com.zb.kl.busi.model.entity.ModelBaseEntity;
import com.zb.kl.common.APIResponse;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

import static org.apache.commons.lang3.SystemUtils.getUserName;

/**
 * 将接口响应数据优化，添加或丰富用户信息 （IPage、List、Entity等）
 *
 * @author qianyue
 * @since 2024-10-12
 */
@Slf4j
@Aspect
@Component
@Order(3)
public class ResponseOptimizeAspect {

    @Resource
    private CommonInterface commonInterface;

    private final String detailPointcutStr = "execution(* com.zb.kl.busi.model.controller.*Controller.detail**(..))";

    private final String getPointcutStr = "execution(* com.zb.kl.busi.model.controller.*Controller.getModel**(..))";

    @Pointcut(value = detailPointcutStr)
    public void detailPointcut() {}

    @Pointcut(value = getPointcutStr)
    public void getPointcut() {}

//    @AfterReturning(returning = "response", pointcut = "detailPointcut()")
//    public void afterReturningDetail(JoinPoint joinPoint, Object response) {
//        log.info("afterReturningDetail.........................");
//    }

    @Around("detailPointcut()")
    public Object aroundDetail(ProceedingJoinPoint joinPoint) throws Throwable {
        log.info("detailAround.........................");
        Object proceed = joinPoint.proceed();
        if(proceed instanceof APIResponse<?> result) {
            Object data = result.getData();
            handler(data);
        }
        return proceed;
    }

    private void handler(Object obj) {
        if (obj instanceof ModelBaseEntity entity) {
            String creatorId = entity.getCreatorId();
            if (StrUtil.isNotEmpty(creatorId)) {
                UserDto realTimeUser = commonInterface.getRealTimeUsersById(creatorId);
                if (realTimeUser != null) {
                    String username = realTimeUser.getUserName();
                    entity.setCreatorName(username);
                }
            }
            String updaterId = entity.getUpdaterId();
            if (StrUtil.isNotEmpty(updaterId)) {
                UserDto realTimeUser = commonInterface.getRealTimeUsersById(updaterId);
                if (realTimeUser != null) {
                    String username = realTimeUser.getUserName();
                    entity.setUpdaterName(username);
                }
            }
        }
    }

    @Around("getPointcut()")
    public Object getAround(ProceedingJoinPoint joinPoint) throws Throwable {
        log.info("getAround.........................");
        Object proceed = joinPoint.proceed();
        if(proceed instanceof APIResponse<?> result) {
            Object data = result.getData();
            if(data instanceof Page<?> page) {
                List<?> records = page.getRecords();
                for (Object obj : records) {
                    handler(obj);
                }
            } else if (data instanceof List<?> list) {
                for (Object obj : list) {
                    handler(obj);
                }
            }
        }
        return proceed;
    }









//    public Object aroundDetail(ProceedingJoinPoint joinPoint) throws Throwable {
//        log.info("detailAround.........................");
//        Object proceed = joinPoint.proceed();
//        if(proceed instanceof APIResponse) {
//            APIResponse<?> result = (APIResponse<?>) proceed;
//            //如果data数据为null，则去获取返回data数据方法的返回值类型
//            if(result.getData() != null) {
//                MethodSignature signature = (MethodSignature) joinPoint.getSignature();
//                Type type = signature.getMethod().getGenericReturnType();
//                System.out.println("返回类型：" + type);
//                //com.plan.map.config.query.R<java.util.List<com.plan.map.module.test.entity.SgTmsNeB>>
//                ParameterizedType parameterizedType = (ParameterizedType) type;
//                Type[] actualTypeArguments = parameterizedType.getActualTypeArguments();
//                for (Type t : actualTypeArguments) {
//                    System.out.println(t.getTypeName());
//                    //java.util.List<com.plan.map.module.test.entity.SgTmsNeB>
//                    if(t.getTypeName().contains("java.util.List")) {
//                        APIResponse<List<?>> reList = new APIResponse<>();
//                        BeanUtils.copyProperties(result, reList);
//                        reList.setData(new ArrayList<>());
//                        return reList;
//                    }
//                    //其他默认值处理
//                }
//            }
//        }
//        return proceed;
//    }
}
