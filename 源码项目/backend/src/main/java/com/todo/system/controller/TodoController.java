package com.todo.system.controller;

import com.todo.system.common.PageResult;
import com.todo.system.common.Result;
import com.todo.system.dto.BatchDTO;
import com.todo.system.dto.TodoDTO;
import com.todo.system.dto.TodoQueryDTO;
import com.todo.system.service.TodoService;
import com.todo.system.vo.BatchResultVO;
import com.todo.system.vo.TodoVO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/todo")
public class TodoController {

    @Autowired
    private TodoService todoService;

    @PostMapping
    public Result<TodoVO> createTodo(@Valid @RequestBody TodoDTO todoDTO) {
        TodoVO todoVO = todoService.createTodo(todoDTO);
        return Result.success("创建成功", todoVO);
    }

    @GetMapping("/list")
    public Result<PageResult<TodoVO>> getTodoList(TodoQueryDTO queryDTO) {
        PageResult<TodoVO> pageResult = todoService.getTodoList(queryDTO);
        return Result.success("查询成功", pageResult);
    }

    @GetMapping("/{id}")
    public Result<TodoVO> getTodoById(@PathVariable Integer id) {
        TodoVO todoVO = todoService.getTodoById(id);
        return Result.success("查询成功", todoVO);
    }

    @PutMapping("/{id}")
    public Result<TodoVO> updateTodo(@PathVariable Integer id, @Valid @RequestBody TodoDTO todoDTO) {
        TodoVO todoVO = todoService.updateTodo(id, todoDTO);
        return Result.success("修改成功", todoVO);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteTodo(@PathVariable Integer id) {
        todoService.deleteTodo(id);
        return Result.success("删除成功", null);
    }

    @PutMapping("/{id}/complete")
    public Result<TodoVO> completeTodo(@PathVariable Integer id) {
        TodoVO todoVO = todoService.completeTodo(id);
        return Result.success("标记完成成功", todoVO);
    }

    @PutMapping("/{id}/uncomplete")
    public Result<TodoVO> uncompleteTodo(@PathVariable Integer id) {
        TodoVO todoVO = todoService.uncompleteTodo(id);
        return Result.success("取消完成成功", todoVO);
    }

    @DeleteMapping("/batch")
    public Result<BatchResultVO> batchDelete(@Valid @RequestBody BatchDTO batchDTO) {
        BatchResultVO result = todoService.batchDelete(batchDTO);
        return Result.success("批量删除成功", result);
    }

    @PutMapping("/batch/complete")
    public Result<BatchResultVO> batchComplete(@Valid @RequestBody BatchDTO batchDTO) {
        BatchResultVO result = todoService.batchComplete(batchDTO);
        return Result.success("批量标记成功", result);
    }
}
