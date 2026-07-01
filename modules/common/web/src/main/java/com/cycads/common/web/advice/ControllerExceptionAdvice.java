package com.cycads.common.web.advice;

import com.cycads.common.core.exception.BusException;
import com.cycads.common.web.data.ResponseResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 控制器AdviceHandle
 */
@RestControllerAdvice
@SuppressWarnings("rawtypes")
public class ControllerExceptionAdvice{

    /**
     * 统一异常处理
     *
     * @param exception
     * @return
     */
    @ExceptionHandler(Exception.class)
    public ResponseResult<Void> handleException(Exception exception) {
        BusException busException;
        if (exception instanceof BusException asException) {
            busException = asException;
        } else {
            busException = convertException(exception);
        }
        return ResponseResult.fail(busException.getCode(), busException.getMessage());
    }

    private BusException convertException(Exception exception) {
        return new BusException(exception.getMessage(), exception);
    }

}
