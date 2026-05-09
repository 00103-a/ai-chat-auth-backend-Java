package com.example.demo.context;

public class UserContext {
    // ThreadLocal 为每个线程独立存储数据，避免并发请求的数据混淆
    private static final ThreadLocal<String> currentUser = new ThreadLocal<>();
    /**
     * 设置当前用户（通常在拦截器中调用）
     * @param username 登录用户名
     */
    public static void setCurrentUser(String username){
        currentUser.set(username);
    }
    /**
     * 获取当前用户（在 Controller / Service 中调用）
     * @return 用户名
     */
    public static String getCurrentUser(){
        return currentUser.get();
    }
    /**
     * 清除当前用户（请求结束后调用，防止内存泄漏）
     */
    public static void clear(){
        currentUser.remove();
    }
}
