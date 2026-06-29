package com.todo.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("事项内容")
public class Todo {
    @TableId(type = IdType.AUTO)
    private Integer id;

    @TableField("待办内容")
    private String content;

    @TableField("创建时间")
    private LocalDateTime createTime;

    @TableField("完成时间")
    private LocalDateTime completeTime;

    @TableField("分类ID")
    private Integer categoryId;

    @TableField("用户ID")
    private Integer userId;

    @TableField("重要程度ID")
    private Integer importanceId;

    @TableField("状态ID")
    private Integer statusId;
}
