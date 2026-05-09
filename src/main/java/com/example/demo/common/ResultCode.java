package com.example.demo.common;

import lombok.Data;

public enum ResultCode {

    SUCCESS(200,"操作成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或token无效"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),

    // 业务错误码范围 1000~1999
    USER_NOT_FOUND(1001, "用户不存在"),
    PASSWORD_ERROR(1002, "密码错误"),
    USER_EXISTS(1003, "用户已存在"),

    // JWT 错误码范围 2000~2099
    TOKEN_EXPIRED(2001, "token已过期"),
    TOKEN_INVALID(2002, "token无效或格式错误"),
    TOKEN_MISSING(2003, "缺少token"),
    Authorization_Fault(3001,"缺少或无效的Authorization头"),

    // 系统级错误
    INTERNAL_ERROR(500, "系统内部错误"),
    //限流错误码
    TOO_MANY_REQUEST(429,"请求过于频繁，请稍后重试");
    private final int code;
    private final String message;

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }



}
