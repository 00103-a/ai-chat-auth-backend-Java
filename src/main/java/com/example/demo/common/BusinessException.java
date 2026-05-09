package com.example.demo.common;

import lombok.Getter;

/**
 * 业务异常类
 * 企业规范：继承 RuntimeException，避免强制 try-catch，由全局处理器统一处理
 */
@Getter
public class BusinessException extends RuntimeException{
    private final int code;
    private final String msg;
    // 使用枚举构造
    public BusinessException(ResultCode resultCode){
        super((resultCode.getMessage()));
        this.code = resultCode.getCode();
        this.msg = resultCode.getMessage();
    }
    public BusinessException(ResultCode resultCode,String customMsg){
        super(customMsg);
        this.code = resultCode.getCode();
        this.msg = customMsg;
    }
}
