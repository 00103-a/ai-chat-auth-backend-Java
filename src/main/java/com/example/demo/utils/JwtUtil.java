package com.example.demo.utils;

import com.example.demo.common.BusinessException;
import com.example.demo.common.ResultCode;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtUtil {
    private static final Logger log = LoggerFactory.getLogger(JwtUtil.class);

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.access-expiration}")
    private long accessExpiration;

    @Value("${jwt.refresh-expiration}")
    private long refreshExpiration;

    private static SecretKey KEY;
    private static long ACCESS_EXPIRATION;
    private static long REFRESH_EXPIRATION;

    @PostConstruct
    public void init() {
        KEY = Keys.hmacShaKeyFor(secret.getBytes());
        ACCESS_EXPIRATION = accessExpiration;
        REFRESH_EXPIRATION = refreshExpiration;
    }

//    private static final long EXPIRATION_TIME = 1000 * 60 * 60; // 1小时
    /**
     * 生成 Access Token（短时效）
     */
//创建username专属的token(Access)
    public static String generateAccessToken(String username) {
        return Jwts.builder().subject(username).claim("type","access").issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + ACCESS_EXPIRATION)).signWith(KEY)
                .compact();
    }
    //生成长时效Key(Refresh Token)
    public static String generateRefreshToken(String username){
        return Jwts.builder().subject(username).claim("type","refresh").issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + REFRESH_EXPIRATION)).signWith(KEY)
                .compact();
    }

//从token中解析用户的username信息
    public static String getUsernameFromToken(String token) {
        Claims claims = Jwts.parser().verifyWith(KEY).build().parseSignedClaims(token).getPayload();
        return claims.getSubject();
    }
//检测token是否有效
    public static boolean validateToken(String token) {
        try {
            Jwts.parser().verifyWith(KEY).build().parseSignedClaims(token);
            return true;
        } catch (Exception e) {
            log.warn("Token 验证失败: {}",e.getMessage());
            return false;
        }
    }
    //判断token类型
    public static String getTokenType(String token){
        Claims claims = Jwts.parser().verifyWith(KEY).build().parseSignedClaims(token).getPayload();
        return claims.get("type",String.class);
    }
//将Authorization头后的token读取并解析，解出用户的username信息
    /**
     * 验证并解析 Access Token（供拦截器使用）
     */
    public static String resolveAndValidateAccessToken(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new BusinessException(ResultCode.Authorization_Fault);
        }
        String token = authorization.substring(7);
        if (!JwtUtil.validateToken(token)) {
            throw new BusinessException(ResultCode.TOKEN_INVALID);
        }
        String type = getTokenType(token);
        if(!"access".equals(type)){
            throw new BusinessException(ResultCode.TOKEN_INVALID,"token 类型错误，请使用 access token");
        }
        return getUsernameFromToken(token);
    }
    /**
     * 校验 Refresh Token 是否有效
     */
    public static boolean validateRefreshToken(String token){
        if(!validateToken(token))
            return false;
        String type = getTokenType(token);
        return "refresh".equals(type);
    }
    // JwtUtil.java 加一个方法
    public static String resolveAndValidateRefreshToken(String authorization) {
        // 要求客户端在 Authorization 头中携带 Refresh Token
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new BusinessException(ResultCode.Authorization_Fault);
        }
        String refreshToken = authorization.substring(7);
        if (!validateRefreshToken(refreshToken)) {
            throw new BusinessException(ResultCode.TOKEN_INVALID);
        }
        return getUsernameFromToken(refreshToken);
    }

}