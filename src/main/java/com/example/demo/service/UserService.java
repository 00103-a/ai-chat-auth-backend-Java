package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.example.demo.common.BusinessException;
import com.example.demo.common.ResultCode;
import com.example.demo.dto.TokenDTO;
import com.example.demo.entity.User;
import com.example.demo.mapper.UserMapper;
import com.example.demo.utils.BCryptUtil;
import com.example.demo.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestHeader;

import static com.baomidou.mybatisplus.extension.toolkit.Db.save;

@Service
public class UserService {
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private UserMapper userMapper;
    //接受前端传进来的username，password
    public void register(String username,String password){
        User existing = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername,username));
        if (existing != null){
           throw new BusinessException(ResultCode.USER_EXISTS);
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(BCryptUtil.encode(password));
        userMapper.insert(user);
    }
    public TokenDTO login(String username, String password){
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername,username));
        if(user == null){
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        if(!BCryptUtil.matches(password,user.getPassword())) {
            throw new BusinessException(ResultCode.PASSWORD_ERROR);
        }
            String accessToken = JwtUtil.generateAccessToken(username);
            String refreshToken = JwtUtil.generateRefreshToken(username);
            return new TokenDTO(accessToken,refreshToken);

    }
    //有拦截器后不再需要
//    public User getUserInfo(String authorization){
//        String username = null;
//        try {
//            username = JwtUtil.resolveAndValidateToken(authorization);
//        } catch (Exception e) {
//          return null;
//        }
//        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername,username));
//        if(user == null){
//            return null;
//        }
//        user.setPassword(null);
//        return user;
//    }
public User getUserByUsername(String username){
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername,username));

        if (user != null) {
            user.setPassword(null);
    }else{
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
    return user;
}
}

