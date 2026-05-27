package com.pariys.HealthPlatform.framework.starter.error.exception;


import com.pariys.HealthPlatform.framework.starter.error.errorcode.BaseErrorCode;
import com.pariys.HealthPlatform.framework.starter.error.errorcode.IErrorCode;

import java.util.Optional;

/**
 * 服务端异常
 *
 */
public class ServiceException extends AbstractException {

    /**
     * 接受错误码的构造函数
     *
     */
    public ServiceException(IErrorCode errorCode) {
        this(null, errorCode);
    }

    /**
     * 接受错误信息的构造函数
     *
     */
    public ServiceException(String message) {
        this(message, null, BaseErrorCode.SERVICE_ERROR);
    }

    /**
     * 接受错误码和错误信息的构造函数
     *
     */
    public ServiceException(String message, IErrorCode errorCode) {
        this(message, null, errorCode);
    }

    /**
     * 接受错误码、错误信息与异常链的构造函数
     *
     */
    public ServiceException(String message, Throwable throwable, IErrorCode errorCode) {
        super(Optional.ofNullable(message).orElse(errorCode.message()), throwable, errorCode);
    }

    /**
     * 将异常码与异常信息组装成字符串
     *
     */
    @Override
    public String toString() {
        return "ServiceException{" + "code='" + errorCode + "'," + "message='" + errorMessage + "'" + '}';
    }
}
