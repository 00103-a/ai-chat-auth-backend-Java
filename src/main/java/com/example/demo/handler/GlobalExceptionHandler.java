package com.example.demo.handler;

import com.example.demo.common.BusinessException;
import com.example.demo.common.Result;
import com.example.demo.common.ResultCode;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.security.SignatureException;
import java.util.stream.Collectors;

/**
 * 全局异常处理器
 * 作用：统一拦截 Controller 抛出的异常，并返回统一格式给前端
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理 @Valid / @Validated 参数校验失败异常
     *
     * @param ex 参数校验异常对象
     * @return 自定义统一返回结果
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<String> handleValidationExceptions(MethodArgumentNotValidException ex){

        // 从异常中获取所有字段错误信息
        // getFieldErrors() 返回 List<FieldError>
        String errorMsg = ex.getBindingResult()
                .getFieldErrors()      // 获取所有字段校验错误
                .stream()              // 转为流，方便处理
                .map(FieldError::getDefaultMessage) // 提取每个字段的错误提示信息
                .collect(Collectors.joining(","));  // 用逗号拼接成一个字符串

        // 返回统一错误格式（状态码 + 错误信息）
        return Result.error(400, errorMsg);
    }

    /**
     * 处理自定义业务异常（用户已存在、密码错误、用户不存在等）
     */
   @ExceptionHandler(BusinessException.class)
   public Result<String> handleBusinessException(BusinessException e){
       return Result.error(e.getCode(),e.getMsg());
   }
    /**
     * 处理 JWT token 过期
     */
    @ExceptionHandler(ExpiredJwtException.class)
    public Result<String> handleExpiredJwtException(ExpiredJwtException e){
        return Result.error(ResultCode.TOKEN_EXPIRED.getCode(),ResultCode.TOKEN_EXPIRED.getMessage());
    }
    /**
     * 处理 JWT 格式错误
     */
    @ExceptionHandler(MalformedJwtException.class)
    public Result<String> handleMalformedJwtException(MalformedJwtException e){
        return Result.error(ResultCode.TOKEN_INVALID.getCode(),"token格式错误");
    }
    /**
     * 处理 JWT 签名无效（token 被篡改）
     */
    @ExceptionHandler(SignatureException.class)
    public Result<String> handleSignatureException(SignatureException e) {
        return Result.error(ResultCode.TOKEN_INVALID.getCode(), ResultCode.TOKEN_INVALID.getMessage());
    }

    @ExceptionHandler(RuntimeException.class)
    public Result<String> handleRuntimeException(Exception e){
        return Result.error(ResultCode.Authorization_Fault.getCode(),ResultCode.Authorization_Fault.getMessage());
    }
    /**
     * 处理其他未捕获的异常（兜底）
     */
    @ExceptionHandler(Exception.class)
    public Result<String> handleException(Exception e){
        return Result.error(ResultCode.INTERNAL_ERROR.getCode(),ResultCode.INTERNAL_ERROR.getMessage());
    }

}