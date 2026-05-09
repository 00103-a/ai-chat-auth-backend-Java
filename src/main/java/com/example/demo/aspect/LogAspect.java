package com.example.demo.aspect;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;


/**
 * 全局日志切面
 * 作用：拦截所有 Controller 方法，自动打印请求参数、响应结果、执行耗时
 * 企业规范：统一日志格式，便于后续接入 ELK 等日志平台
 */
@Aspect
@Component
public class LogAspect {
    //日志记录器
    private static final Logger log = LoggerFactory.getLogger(LogAspect.class);
    // 用于将对象转为 JSON 字符串
    private final ObjectMapper objectMapper = new ObjectMapper();
    /**
     * 切点：匹配 com.example.demo.controller 包及其子包下的所有类的所有方法
     * 即拦截所有 Controller 中的方法
     */
    @Pointcut("execution(* com.example.demo.controller..*.*(..))")
    public void controllerMethod(){}
    /**
     * 环绕通知：在目标方法执行前后进行日志记录
     * @param joinPoint 连接点，包含了目标方法的信息
     * @return 目标方法的返回值
     * @throws Throwable 目标方法可能抛出的异常
     */
    @Around("controllerMethod()")
    public Object around(ProceedingJoinPoint joinPoint)throws Throwable {
        // 获取当前请求的 HttpServletRequest 对象（通过 Spring 的 RequestContextHolder）
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return joinPoint.proceed();
        }
        HttpServletRequest request = attributes.getRequest();
        // 记录开始时间（纳秒，提高精度）
        long startTime = System.nanoTime();
        // 收集请求信息
        String url = request.getRequestURI().toString();
        String httpMethod = request.getMethod();
        String clientIp = getClientIp(request);
        String params = getParams(joinPoint.getArgs());
        // 请求参数

        // 执行目标方法
        Object result = null;
        Exception exception = null;
        long elapsedMs;
        try {
            result = joinPoint.proceed();
            return result;
        } catch (Exception e) {
            exception = e;
            throw e;
        } finally {
            // 计算耗时（转换为毫秒）
            elapsedMs = (System.nanoTime() - startTime) / 1_000_000;
            // 构建日志内容
            StringBuilder logMsg = new StringBuilder("\n========== [AOP 日志] ==========");
            logMsg.append("\n URL:").append(url);
            logMsg.append("\n▶ HTTP Method: ").append(httpMethod);
            logMsg.append("\n▶ Client IP: ").append(clientIp);
            logMsg.append("\n▶ Parameters: ").append(params);

            if (exception == null) {
                // 正常响应：将结果转为 JSON，并限制长度（避免超大响应撑爆日志）
                String respStr = objectMapper.writeValueAsString(result);
                if (respStr.length() > 1000) {
                    respStr = respStr.substring(0, 1000) + "...(截断)";
                }
                logMsg.append("\n Response:").append(respStr);
            } else {
                logMsg.append("\n Exception:").append(exception.getMessage());
            }
            logMsg.append("\n Time Cost:").append(elapsedMs).append(" ms");
            logMsg.append("\n=================================");
            // 打印日志（info 级别）
            log.info(logMsg.toString());
        }
    }
    /**
     * 获取客户端真实 IP（支持反向代理）
     * 企业规范：很多项目会经过 Nginx 等代理，需要读取 X-Forwarded-For 头
     */
    /**
     * 获取客户端真实 IP（兼容代理 / 网关 / 负载均衡）
     */
    private String getClientIp(HttpServletRequest request) {

        // 1️⃣ 优先从 X-Forwarded-For 获取（最常见，Nginx / 网关会设置）
        String ip = request.getHeader("X-Forwarded-For");

        // 2️⃣ 如果为空或无效，尝试其他代理头
        if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }

        if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }

        // 3️⃣ 最后兜底：直接从请求获取（可能是代理IP）
        if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }

        // 4️⃣ 多级代理情况：
        // X-Forwarded-For 可能是： client, proxy1, proxy2
        // 真实客户端 IP 永远是第一个
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }

        // 5️⃣ 防止返回 null
        // 将 IPv6 回环地址转为 IPv4 形式
        if ("0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip)) {
            ip = "127.0.0.1";
        }
        return ip == null ? "" : ip;
    }
    /**
     * 获取请求参数（转为 JSON 格式，但忽略 HttpServletRequest、文件上传等对象）
     */
    private String getParams(Object[] args){
        if(args == null || args.length == 0){
            return "[]";
        }
        Map<String,Object> paramMap = new HashMap<>();
        for (int i = 0; i < args.length; i++) {
            Object arg = args[i];
            if(arg instanceof HttpServletRequest)
                continue;
            // 文件上传：只记录文件名
            if(arg instanceof MultipartFile){
                paramMap.put("file_" + i,((MultipartFile) arg).getOriginalFilename());
                continue;
            }
            // 二进制数据：只标记类型
            if(arg instanceof byte[]){
                paramMap.put("binary_" + i,"[二进制数据]");
                continue;
            }
            paramMap.put("param_" + i,arg);
        }
        try {
            return objectMapper.writeValueAsString(paramMap);
        }catch (JsonProcessingException e){
            return  "[参数化序列失败]";
        }

    }

}
