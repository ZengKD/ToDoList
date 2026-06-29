package com.todo.system.service;

import com.todo.system.common.PageResult;
import com.todo.system.dto.BatchDTO;
import com.todo.system.dto.TodoDTO;
import com.todo.system.dto.TodoQueryDTO;
import com.todo.system.vo.BatchResultVO;
import com.todo.system.vo.TodoVO;

public interface TodoService {
    TodoVO createTodo(TodoDTO todoDTO);
    PageResult<TodoVO> getTodoList(TodoQueryDTO queryDTO);
    TodoVO getTodoById(Integer id);
    TodoVO updateTodo(Integer id, TodoDTO todoDTO);
    void deleteTodo(Integer id);
    TodoVO completeTodo(Integer id);
    TodoVO uncompleteTodo(Integer id);
    BatchResultVO batchDelete(BatchDTO batchDTO);
    BatchResultVO batchComplete(BatchDTO batchDTO);
}
