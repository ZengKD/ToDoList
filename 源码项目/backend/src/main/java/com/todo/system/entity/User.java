package com.todo.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("用户表")
public class User {
    @TableId(type = IdType.AUTO)
    private Integer id;

    @TableField("昵称")
    private String nickname;

    @TableField("登录名")
    private String loginName;

    @TableField("密码")
    private String password;
}
