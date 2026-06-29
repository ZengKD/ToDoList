package com.todo.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.todo.system.entity.Todo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface TodoMapper extends BaseMapper<Todo> {

    @Select("SELECT t.*, c.备注 as categoryName, i.备注 as importanceName, s.备注 as statusName " +
            "FROM 事项内容 t " +
            "LEFT JOIN 字典表 c ON t.分类ID = c.ID " +
            "LEFT JOIN 字典表 i ON t.重要程度ID = i.ID " +
            "LEFT JOIN 字典表 s ON t.状态ID = s.ID " +
            "WHERE t.用户ID = #{userId} AND t.创建时间 BETWEEN #{startTime} AND #{endTime}")
    List<Map<String, Object>> selectByUserIdAndTimeRangeWithDict(@Param("userId") Integer userId,
                                                                    @Param("startTime") LocalDateTime startTime,
                                                                    @Param("endTime") LocalDateTime endTime);
}
