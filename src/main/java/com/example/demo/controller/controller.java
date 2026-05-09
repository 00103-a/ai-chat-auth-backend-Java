package com.example.demo.controller;

import com.example.demo.annotation.RateLimit;
import com.example.demo.common.Result;
import com.example.demo.context.UserContext;
import com.example.demo.dto.LoginDTO;
import com.example.demo.dto.RegisterDTO;
import com.example.demo.dto.TokenDTO;
import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import com.example.demo.utils.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/user")
public class controller {
//自动注入userService，方便调用方法
    @Autowired
    private UserService userService;

//POST请求,注册
   // 限流注解 一分钟内最多注册3次
    @RateLimit(maxRequests = 3, timeWindow = 60)
    @PostMapping("register")
    public Result<String> register(@Valid @RequestBody RegisterDTO registerDTO){
        userService.register(registerDTO.getUsername(), registerDTO.getPassword());
        return Result.success("注册成功");
    }
    //POST请求，用于登录 限流注解// 一分钟内最多注册3次
    @RateLimit(maxRequests = 3, timeWindow = 60)
    @PostMapping("login")
    public Result<TokenDTO> login(@Valid @RequestBody LoginDTO loginDTO){
        TokenDTO token = userService.login(loginDTO.getUsername(),loginDTO.getPassword());
            return Result.success(token);
        }


    @GetMapping("info")
    public ResponseEntity<?> getUserInfo(){
          String username = UserContext.getCurrentUser();
          User user = userService.getUserByUsername(username);
          return ResponseEntity.ok(user);
    }
/**
 * 刷新 Access Token
 * 客户端在 Access Token 过期后，使用 Refresh Token 换取新的 Access Token
 */
    @PostMapping("refresh")
    public Result<String> refresh(@RequestHeader("Authorization") String refreshTokenHeader){
        String username = JwtUtil.resolveAndValidateRefreshToken(refreshTokenHeader);
        String newAccessToken = JwtUtil.generateAccessToken(username);
        return Result.success(newAccessToken);
    }
}
