package com.example.demo.annotation;

import java.lang.annotation.*;

/**
 * 限流注解
 * 标记在 Controller 方法上，限制该接口的访问频率
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimit {
    /**
     * 时间窗口内最大请求次数（默认 10 次）
     */
    int maxRequests() default 10;
    /**
     * 时间窗口（单位：秒，默认 60 秒）
     */
    int timeWindow() default 60;
}
