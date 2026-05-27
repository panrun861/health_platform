package com.pariys.HealthPlatform.framework.starter.error.errorcode;

import lombok.AllArgsConstructor;


/**
 * 错误码枚举
 *
 */
@AllArgsConstructor
public enum BaseErrorCode implements IErrorCode {
    // 一级宏观错误码 客户端错误
    CLIENT_ERROR("A000001", "用户端错误"),

    // 二级宏观错误码 用户注册错误
    USER_REGISTER_ERROR("A000100", "用户注册失败"),
    USER_NAME_VERIFY_ERROR("A000101", "用户名校验失败"),
    USER_NAME_EXIST_ERROR("A000102", "用户名已存在"),
    PASSWORD_VERIFY_ERROR("A000110", "密码校验失败"),
    PHONE_VERIFY_ERROR("A000120", "手机号校验失败"),
    PHONE_EXIST_ERROR("A000121", "手机号已被占用"),
    MAIL_VERIFY_ERROR("A000130", "邮箱格式校验失败"),
    MAIL_EXIST_ERROR("A000131", "邮箱已被占用"),
    USER_NAME_OR_PASSWORD_ERROR("A000140", "账号不存在或密码错误"),


    // 一级宏观错误码 系统执行出错
    SERVICE_ERROR("B000001", "系统执行出错"),
    MINIO_ERROR("B000100", "Minio存储桶发生错误"),
    MINIO_BUCKET_EXIST_ERROR("B000101", "Minio存储桶发生错误"),
    MINIO_BUCKET_UPLOAD_ERROR("B000102", "文件上传Minio发生错误"),
    MINIO_FILE_EXIST_ERROR("B000103", "Minio中不存在此文件"),
    MINIO_FILE_DELETE_ERROR("B000104", "Minio删除文件错误"),
    MYSQL_ERROR("B000200", "数据库错误"),
    MYSQL_INSERT_ERROR("B000201", "数据库插入错误"),
    MYSQL_UPDATE_ERROR("B000202", "数据库更新错误"),
    USER_FILE_UPLOAD_ERROR("A000100", "用户文件上传失败"),
    USER_FILE_VERIFY_ERROR("A000101", "用户文件校验失败"),

    // 一级宏观错误码 调用第三方服务出错
    REMOTE_ERROR("C000001", "调用第三方服务出错");

    private final String code;      // 错误码

    private final String message;   // 错误信息

    /**
     * 返回错误码
     *
     */
    @Override
    public String code() {
        return code;
    }

    /**
     * 返回错误信息
     *
     */
    @Override
    public String message() {
        return message;
    }
}
