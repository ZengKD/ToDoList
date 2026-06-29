package com.todo.system.controller;

import com.todo.system.common.Result;
import com.todo.system.service.DictService;
import com.todo.system.vo.AllDictVO;
import com.todo.system.vo.DictVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dict")
public class DictController {

    @Autowired
    private DictService dictService;

    @GetMapping("/category/list")
    public Result<List<DictVO>> getCategoryList() {
        List<DictVO> list = dictService.getCategoryList();
        return Result.success("查询成功", list);
    }

    @PostMapping("/category")
    public Result<DictVO> addCategory(@RequestBody Map<String, String> body) {
        String name = body.get("name");
        DictVO dictVO = dictService.addCategory(name);
        return Result.success("创建成功", dictVO);
    }

    @PutMapping("/category/{id}")
    public Result<DictVO> updateCategory(@PathVariable Integer id, @RequestBody Map<String, String> body) {
        String name = body.get("name");
        DictVO dictVO = dictService.updateCategory(id, name);
        return Result.success("修改成功", dictVO);
    }

    @DeleteMapping("/category/{id}")
    public Result<Void> deleteCategory(@PathVariable Integer id) {
        dictService.deleteCategory(id);
        return Result.success("删除成功", null);
    }

    @GetMapping("/importance/list")
    public Result<List<DictVO>> getImportanceList() {
        List<DictVO> list = dictService.getImportanceList();
        return Result.success("查询成功", list);
    }

    @PostMapping("/importance")
    public Result<DictVO> addImportance(@RequestBody Map<String, String> body) {
        String name = body.get("name");
        DictVO dictVO = dictService.addImportance(name);
        return Result.success("创建成功", dictVO);
    }

    @PutMapping("/importance/{id}")
    public Result<DictVO> updateImportance(@PathVariable Integer id, @RequestBody Map<String, String> body) {
        String name = body.get("name");
        DictVO dictVO = dictService.updateImportance(id, name);
        return Result.success("修改成功", dictVO);
    }

    @DeleteMapping("/importance/{id}")
    public Result<Void> deleteImportance(@PathVariable Integer id) {
        dictService.deleteImportance(id);
        return Result.success("删除成功", null);
    }

    @GetMapping("/status/list")
    public Result<List<DictVO>> getStatusList() {
        List<DictVO> list = dictService.getStatusList();
        return Result.success("查询成功", list);
    }

    @PostMapping("/status")
    public Result<DictVO> addStatus(@RequestBody Map<String, String> body) {
        String name = body.get("name");
        DictVO dictVO = dictService.addStatus(name);
        return Result.success("创建成功", dictVO);
    }

    @PutMapping("/status/{id}")
    public Result<DictVO> updateStatus(@PathVariable Integer id, @RequestBody Map<String, String> body) {
        String name = body.get("name");
        DictVO dictVO = dictService.updateStatus(id, name);
        return Result.success("修改成功", dictVO);
    }

    @DeleteMapping("/status/{id}")
    public Result<Void> deleteStatus(@PathVariable Integer id) {
        dictService.deleteStatus(id);
        return Result.success("删除成功", null);
    }

    @GetMapping("/all")
    public Result<AllDictVO> getAllDict() {
        AllDictVO allDictVO = dictService.getAllDict();
        return Result.success("查询成功", allDictVO);
    }
}
