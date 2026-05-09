package com.example.demo.interceptor;

import com.example.demo.common.BusinessException;
import com.example.demo.common.ResultCode;
import com.example.demo.context.UserContext;
import com.example.demo.entity.User;
import com.example.demo.utils.JwtUtil;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import io.jsonwebtoken.security.SignatureException;   // ✅ 正确


/**
 * JWT 拦截器
 * 作用：在请求进入 Controller 之前，验证用户是否携带合法的 Token
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    /**
     * 在 Controller 执行之前执行
     * 用于校验 JWT Token
     *
     * @return true：放行请求；false：拦截请求
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        // 从请求头中获取 Authorization（一般格式：Bearer xxx.xxx.xxx）
        String authorization = request.getHeader("Authorization");

        if (authorization == null || authorization.trim().isEmpty()) {
            throw new BusinessException(ResultCode.TOKEN_MISSING);
        }
        try {
            // 解析并校验 Token，返回用户名（如果失败会抛异常）
            String username = JwtUtil.resolveAndValidateAccessToken(authorization);

            // 将当前用户信息存入 ThreadLocal（方便后续使用）
            UserContext.setCurrentUser(username);

            // 校验通过，放行请求
            return true;
        }catch (BusinessException e) {
            throw e;
        } catch (ExpiredJwtException e) {
            throw e;
        } catch (SignatureException e) {
            throw e;
        } catch (MalformedJwtException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(ResultCode.TOKEN_INVALID);
        }

    }

    /**
     * 请求完成后执行（无论是否异常）
     * 用于清理 ThreadLocal，防止线程复用导致数据污染
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {

        // 清除当前线程中的用户信息（非常重要！）
        UserContext.clear();
    }
}