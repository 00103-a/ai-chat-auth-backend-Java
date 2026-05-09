package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("user")  //指定数据库表名
public class User {
    @TableId(type = IdType.AUTO)//主键自增
    private Long id;
    private String username;
    private String password;
}
