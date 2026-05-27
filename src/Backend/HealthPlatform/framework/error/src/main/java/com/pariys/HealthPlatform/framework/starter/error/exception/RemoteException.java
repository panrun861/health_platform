package com.pariys.HealthPlatform.framework.starter.error.exception;


import com.pariys.HealthPlatform.framework.starter.error.errorcode.BaseErrorCode;
import com.pariys.HealthPlatform.framework.starter.error.errorcode.IErrorCode;

/**
 * 远程服务调用异常
 *
 */
public class RemoteException extends AbstractException {

    /**
     * 接受错误码的构造函数
     *
     */
    public RemoteException(IErrorCode errorCode) {
        this(null, null, errorCode);
    }

    /**
     * 接受错误信息的构造函数
     *
     */
    public RemoteException(String message) {
        this(message, null, BaseErrorCode.REMOTE_ERROR);
    }

    /**
     * 接受错误码和错误信息的构造函数
     *
     */
    public RemoteException(String message, IErrorCode errorCode) {
        this(message, null, errorCode);
    }

    /**
     * 接受错误码、错误信息与异常链的构造函数
     *
     */
    public RemoteException(String message, Throwable throwable, IErrorCode errorCode) {
        super(message, throwable, errorCode);
    }

    /**
     * 将异常码与异常信息组装成字符串
     *
     */
    @Override
    public String toString() {
        return "RemoteException{" + "code='" + errorCode + "'," + "message='" + errorMessage + "'" + '}';
    }
}
