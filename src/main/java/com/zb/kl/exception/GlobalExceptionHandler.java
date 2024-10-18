package com.zb.kl.exception;

import com.zb.kl.common.APIResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

import java.net.ConnectException;
import java.net.SocketException;

/**
 * @author: guo hao
 * @date: 2024/1/10 18:49
 * @description: 全局异常处理器
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ResponseBody
    @ExceptionHandler(GlobalException.class)
    public APIResponse<Object> handleException(GlobalException e) {
        return APIResponse.failure(e.getCode(), e.getMsg(), e.getData());
    }

    /**
     * 连接服务（构建）异常
     * @param e 异常类型
     * @return 响应
     */
    @ResponseBody
    @ExceptionHandler({ConnectException.class, SocketException.class})
    public APIResponse<Object> socketException(ConnectException e) {
        return APIResponse.failure(1, e.getMessage());
    }
}
