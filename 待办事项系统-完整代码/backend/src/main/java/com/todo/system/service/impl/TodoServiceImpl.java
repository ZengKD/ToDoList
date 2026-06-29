package com.todo.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.todo.system.common.PageResult;
import com.todo.system.common.UserContext;
import com.todo.system.dto.BatchDTO;
import com.todo.system.dto.TodoDTO;
import com.todo.system.dto.TodoQueryDTO;
import com.todo.system.entity.Dict;
import com.todo.system.entity.Todo;
import com.todo.system.mapper.DictMapper;
import com.todo.system.mapper.TodoMapper;
import com.todo.system.service.TodoService;
import com.todo.system.vo.BatchResultVO;
import com.todo.system.vo.TodoVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TodoServiceImpl implements TodoService {

    @Autowired
    private TodoMapper todoMapper;

    @Autowired
    private DictMapper dictMapper;

    @Override
    public TodoVO createTodo(TodoDTO todoDTO) {
        Integer userId = UserContext.getUserId();
        Todo todo = new Todo();
        todo.setContent(todoDTO.getContent());
        todo.setCategoryId(todoDTO.getCategoryId());
        todo.setImportanceId(todoDTO.getImportanceId());
        todo.setStatusId(5);
        todo.setUserId(userId);
        todo.setCreateTime(LocalDateTime.now());
        todoMapper.insert(todo);
        return convertToVO(todo);
    }

    @Override
    public PageResult<TodoVO> getTodoList(TodoQueryDTO queryDTO) {
        Integer userId = UserContext.getUserId();
        Page<Todo> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<Todo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Todo::getUserId, userId);
        if (queryDTO.getCategoryId() != null) {
            wrapper.eq(Todo::getCategoryId, queryDTO.getCategoryId());
        }
        if (queryDTO.getStatusId() != null) {
            wrapper.eq(Todo::getStatusId, queryDTO.getStatusId());
        }
        if (queryDTO.getImportanceId() != null) {
            wrapper.eq(Todo::getImportanceId, queryDTO.getImportanceId());
        }
        if (queryDTO.getKeyword() != null && !queryDTO.getKeyword().isEmpty()) {
            wrapper.like(Todo::getContent, queryDTO.getKeyword());
        }
        if ("asc".equalsIgnoreCase(queryDTO.getSortOrder())) {
            wrapper.orderByAsc(Todo::getCreateTime);
        } else {
            wrapper.orderByDesc(Todo::getCreateTime);
        }
        IPage<Todo> result = todoMapper.selectPage(page, wrapper);
        List<TodoVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        return PageResult.of(voList, result.getTotal(), queryDTO.getPageNum(), queryDTO.getPageSize());
    }

    @Override
    public TodoVO getTodoById(Integer id) {
        Integer userId = UserContext.getUserId();
        Todo todo = todoMapper.selectById(id);
        if (todo == null || !todo.getUserId().equals(userId)) {
            throw new RuntimeException("待办事项不存在");
        }
        return convertToVO(todo);
    }

    @Override
    public TodoVO updateTodo(Integer id, TodoDTO todoDTO) {
        Integer userId = UserContext.getUserId();
        Todo todo = todoMapper.selectById(id);
        if (todo == null || !todo.getUserId().equals(userId)) {
            throw new RuntimeException("待办事项不存在");
        }
        todo.setContent(todoDTO.getContent());
        todo.setCategoryId(todoDTO.getCategoryId());
        todo.setImportanceId(todoDTO.getImportanceId());
        if (todoDTO.getStatusId() != null) {
            todo.setStatusId(todoDTO.getStatusId());
            if (todoDTO.getStatusId() == 3) {
                if (todo.getCompleteTime() == null) {
                    todo.setCompleteTime(LocalDateTime.now());
                }
            } else {
                todo.setCompleteTime(null);
            }
        }
        todoMapper.updateById(todo);
        return convertToVO(todo);
    }

    @Override
    public void deleteTodo(Integer id) {
        Integer userId = UserContext.getUserId();
        Todo todo = todoMapper.selectById(id);
        if (todo == null || !todo.getUserId().equals(userId)) {
            throw new RuntimeException("待办事项不存在");
        }
        todoMapper.deleteById(id);
    }

    @Override
    public TodoVO completeTodo(Integer id) {
        Integer userId = UserContext.getUserId();
        Todo todo = todoMapper.selectById(id);
        if (todo == null || !todo.getUserId().equals(userId)) {
            throw new RuntimeException("待办事项不存在");
        }
        todo.setStatusId(3);
        if (todo.getCompleteTime() == null) {
            todo.setCompleteTime(LocalDateTime.now());
        }
        todoMapper.updateById(todo);
        return convertToVO(todo);
    }

    @Override
    public TodoVO uncompleteTodo(Integer id) {
        Integer userId = UserContext.getUserId();
        Todo todo = todoMapper.selectById(id);
        if (todo == null || !todo.getUserId().equals(userId)) {
            throw new RuntimeException("待办事项不存在");
        }
        todo.setStatusId(5);
        todo.setCompleteTime(null);
        todoMapper.updateById(todo);
        return convertToVO(todo);
    }

    @Override
    public BatchResultVO batchDelete(BatchDTO batchDTO) {
        Integer userId = UserContext.getUserId();
        int success = 0;
        int fail = 0;
        for (Integer id : batchDTO.getIds()) {
            try {
                Todo todo = todoMapper.selectById(id);
                if (todo != null && todo.getUserId().equals(userId)) {
                    todoMapper.deleteById(id);
                    success++;
                } else {
                    fail++;
                }
            } catch (Exception e) {
                fail++;
            }
        }
        BatchResultVO result = new BatchResultVO();
        result.setSuccessCount(success);
        result.setFailCount(fail);
        return result;
    }

    @Override
    public BatchResultVO batchComplete(BatchDTO batchDTO) {
        Integer userId = UserContext.getUserId();
        int success = 0;
        int fail = 0;
        for (Integer id : batchDTO.getIds()) {
            try {
                Todo todo = todoMapper.selectById(id);
                if (todo != null && todo.getUserId().equals(userId)) {
                    todo.setStatusId(3);
                    if (todo.getCompleteTime() == null) {
                        todo.setCompleteTime(LocalDateTime.now());
                    }
                    todoMapper.updateById(todo);
                    success++;
                } else {
                    fail++;
                }
            } catch (Exception e) {
                fail++;
            }
        }
        BatchResultVO result = new BatchResultVO();
        result.setSuccessCount(success);
        result.setFailCount(fail);
        return result;
    }

    private TodoVO convertToVO(Todo todo) {
        TodoVO vo = new TodoVO();
        BeanUtils.copyProperties(todo, vo);
        Dict category = dictMapper.selectById(todo.getCategoryId());
        if (category != null) {
            vo.setCategoryName(category.getRemark());
        }
        Dict importance = dictMapper.selectById(todo.getImportanceId());
        if (importance != null) {
            vo.setImportanceName(importance.getRemark());
        }
        Dict status = dictMapper.selectById(todo.getStatusId());
        if (status != null) {
            vo.setStatusName(status.getRemark());
        }
        return vo;
    }
}
