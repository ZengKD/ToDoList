package com.todo.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.todo.system.entity.Todo;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TodoMapper extends BaseMapper<Todo> {
}
