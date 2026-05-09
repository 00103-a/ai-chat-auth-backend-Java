package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.common.BusinessException;
import com.example.demo.common.ResultCode;
import com.example.demo.dto.TokenDTO;
import com.example.demo.entity.User;
import com.example.demo.mapper.UserMapper;
import com.example.demo.utils.BCryptUtil;
import org.antlr.runtime.Token;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * UserService 单元测试
 * 企业规范：使用 @ExtendWith(MockitoExtension.class) 启用 Mockito
 * 目标：不启动 Spring 容器，只测试 Service 逻辑，依赖的 Mapper 用 Mock 对象模拟
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock
   private UserMapper userMapper;
    // 模拟 Mapper，不连真实数据库
    @InjectMocks
    private UserService userService;
    // 将 Mock 对象注入到 UserService 中
    // 测试用的公共数据
    private String testUsername;
    private String testPassword;
    /**
     * 每个测试方法执行前都会运行这个方法
     * 作用：初始化测试数据，避免重复代码
     */
    @BeforeEach
    void setUp(){
        testUsername = "testUser";
        testPassword = "123456";
    }
    /**
     * 测试注册成功：用户名不存在时，应正常插入数据库
     */
    @Test
    void register_Success(){
        // Arrange（准备）：模拟 userMapper.selectOne 返回 null，表示用户名可用
        // 注意：MyBatis-Plus 的查询条件使用 LambdaQueryWrapper，any() 表示任何条件都匹配
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        userService.register(testUsername,testPassword);
        // Assert（断言）：验证 insert 方法被调用了 1 次，且参数是任何 User 对象
        verify(userMapper,times(1)).insert(any(User.class));
    }
    /**
     * 场景：注册失败，用户名已存在
     * 预期：抛出 BusinessException，错误码为 USER_EXISTS，并且 insert 方法不被调用
     */
    @Test
    void register_UserExists_ThrowBusinessException(){
        User existingUser = new User();
        existingUser.setUsername(testUsername);
        // 断言：执行注册时抛出 BusinessException
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(existingUser);
        BusinessException exception = Assertions.assertThrows(BusinessException.class,() ->
                userService.register(testUsername,testPassword)
                );
        // 验证异常的错误码是否匹配
        Assertions.assertEquals(ResultCode.USER_EXISTS.getCode(),exception.getCode());
        verify(userMapper,never()).insert(any(User.class));
    }
    // ==================== 登录功能测试 ====================
    /**
     * 场景：登录成功（用户名和密码都正确）
     * 预期：返回非空的 token，且 token 中能解析出正确的用户名
     */
@Test
    void login_Success(){
    User user = new User();
    user.setUsername(testUsername);
    user.setPassword(BCryptUtil.encode(testPassword));
    // 2. Mock 行为：当 UserMapper 执行 selectOne 查询时，返回上面准备好的用户对象
    // any(LambdaQueryWrapper.class) 表示不管查询条件是什么，都返回该用户
    when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(user);
    // 3. 执行登录方法（传入明文密码）
    TokenDTO token = userService.login(testUsername,testPassword);
    // 4. 断言：登录成功应返回非空的 token 对象
    Assertions.assertNotNull(token);
}
    /**
     * 测试场景：登录失败，密码错误
     * 预期结果：抛出 BusinessException，且错误码为 PASSWORD_ERROR (1002)
     */
@Test
    void login_WrongPassword_ThrowBusinessException(){
    // 1. 准备模拟用户：用户名正确，但密码为 "correctPass"（正确密码）
    User user = new User();
    user.setUsername(testUsername);
    user.setPassword(BCryptUtil.encode("correctPass"));
    // 2. Mock：查询数据库返回该用户
    when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(user);
    // 3. 断言：当使用错误密码 "wrongPass" 登录时，应抛出 BusinessException
    BusinessException exception = Assertions.assertThrows(BusinessException.class,() ->
            userService.login(testUsername,"wrongPass")
    );
    // 4. 进一步验证：异常的错误码是否为 PASSWORD_ERROR（确保是密码错误而非其他异常）
    Assertions.assertEquals(ResultCode.PASSWORD_ERROR.getCode(),exception.getCode());

}
    /**
     * 测试场景：登录失败，用户不存在
     * 预期结果：抛出 BusinessException，且错误码为 USER_NOT_FOUND (1001)
     */
    @Test
    void login_UserNotFound_ThrowBusinessException() {
        // Mock：查询返回 null（用户不存在）
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        BusinessException exception = Assertions.assertThrows(BusinessException.class,
                () -> userService.login(testUsername, testPassword));

        Assertions.assertEquals(ResultCode.USER_NOT_FOUND.getCode(), exception.getCode());
    }
}
