package com.todo.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.todo.system.entity.Dict;
import com.todo.system.entity.Todo;
import com.todo.system.mapper.DictMapper;
import com.todo.system.mapper.TodoMapper;
import com.todo.system.service.DictService;
import com.todo.system.vo.AllDictVO;
import com.todo.system.vo.DictVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DictServiceImpl implements DictService {

    @Autowired
    private DictMapper dictMapper;

    @Autowired
    private TodoMapper todoMapper;

    private static final List<Integer> CATEGORY_IDS = Arrays.asList(1, 2);
    private static final List<Integer> IMPORTANCE_IDS = Arrays.asList(6, 7);
    private static final List<Integer> STATUS_IDS = Arrays.asList(3, 4, 5);
    private static final List<Integer> BUILTIN_STATUS_IDS = Arrays.asList(3, 4, 5);

    @Override
    public List<DictVO> getCategoryList() {
        LambdaQueryWrapper<Dict> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Dict::getId, CATEGORY_IDS);
        wrapper.orderByAsc(Dict::getId);
        return dictMapper.selectList(wrapper).stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public DictVO addCategory(String name) {
        LambdaQueryWrapper<Dict> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Dict::getRemark, name);
        Dict exist = dictMapper.selectOne(wrapper);
        if (exist != null && CATEGORY_IDS.contains(exist.getId())) {
            throw new RuntimeException("分类名称已存在");
        }
        Dict dict = new Dict();
        dict.setRemark(name);
        dictMapper.insert(dict);
        return convertToVO(dict);
    }

    @Override
    public DictVO updateCategory(Integer id, String name) {
        Dict dict = dictMapper.selectById(id);
        if (dict == null) {
            throw new RuntimeException("分类不存在");
        }
        LambdaQueryWrapper<Dict> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Dict::getRemark, name);
        Dict exist = dictMapper.selectOne(wrapper);
        if (exist != null && !exist.getId().equals(id)) {
            throw new RuntimeException("分类名称已存在");
        }
        dict.setRemark(name);
        dictMapper.updateById(dict);
        return convertToVO(dict);
    }

    @Override
    public void deleteCategory(Integer id) {
        Dict dict = dictMapper.selectById(id);
        if (dict == null) {
            throw new RuntimeException("分类不存在");
        }
        LambdaQueryWrapper<Todo> todoWrapper = new LambdaQueryWrapper<>();
        todoWrapper.eq(Todo::getCategoryId, id);
        Long count = todoMapper.selectCount(todoWrapper);
        if (count > 0) {
            throw new RuntimeException("该分类下有待办事项，无法删除");
        }
        dictMapper.deleteById(id);
    }

    @Override
    public List<DictVO> getImportanceList() {
        LambdaQueryWrapper<Dict> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Dict::getId, IMPORTANCE_IDS);
        wrapper.orderByAsc(Dict::getId);
        return dictMapper.selectList(wrapper).stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public DictVO addImportance(String name) {
        LambdaQueryWrapper<Dict> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Dict::getRemark, name);
        Dict exist = dictMapper.selectOne(wrapper);
        if (exist != null && IMPORTANCE_IDS.contains(exist.getId())) {
            throw new RuntimeException("重要程度名称已存在");
        }
        Dict dict = new Dict();
        dict.setRemark(name);
        dictMapper.insert(dict);
        return convertToVO(dict);
    }

    @Override
    public DictVO updateImportance(Integer id, String name) {
        Dict dict = dictMapper.selectById(id);
        if (dict == null) {
            throw new RuntimeException("重要程度不存在");
        }
        LambdaQueryWrapper<Dict> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Dict::getRemark, name);
        Dict exist = dictMapper.selectOne(wrapper);
        if (exist != null && !exist.getId().equals(id)) {
            throw new RuntimeException("重要程度名称已存在");
        }
        dict.setRemark(name);
        dictMapper.updateById(dict);
        return convertToVO(dict);
    }

    @Override
    public void deleteImportance(Integer id) {
        Dict dict = dictMapper.selectById(id);
        if (dict == null) {
            throw new RuntimeException("重要程度不存在");
        }
        LambdaQueryWrapper<Todo> todoWrapper = new LambdaQueryWrapper<>();
        todoWrapper.eq(Todo::getImportanceId, id);
        Long count = todoMapper.selectCount(todoWrapper);
        if (count > 0) {
            throw new RuntimeException("该重要程度下有待办事项，无法删除");
        }
        dictMapper.deleteById(id);
    }

    @Override
    public List<DictVO> getStatusList() {
        LambdaQueryWrapper<Dict> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Dict::getId, STATUS_IDS);
        wrapper.orderByAsc(Dict::getId);
        return dictMapper.selectList(wrapper).stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public DictVO addStatus(String name) {
        LambdaQueryWrapper<Dict> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Dict::getRemark, name);
        Dict exist = dictMapper.selectOne(wrapper);
        if (exist != null && STATUS_IDS.contains(exist.getId())) {
            throw new RuntimeException("状态名称已存在");
        }
        Dict dict = new Dict();
        dict.setRemark(name);
        dictMapper.insert(dict);
        return convertToVO(dict);
    }

    @Override
    public DictVO updateStatus(Integer id, String name) {
        Dict dict = dictMapper.selectById(id);
        if (dict == null) {
            throw new RuntimeException("状态不存在");
        }
        LambdaQueryWrapper<Dict> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Dict::getRemark, name);
        Dict exist = dictMapper.selectOne(wrapper);
        if (exist != null && !exist.getId().equals(id)) {
            throw new RuntimeException("状态名称已存在");
        }
        dict.setRemark(name);
        dictMapper.updateById(dict);
        return convertToVO(dict);
    }

    @Override
    public void deleteStatus(Integer id) {
        if (BUILTIN_STATUS_IDS.contains(id)) {
            throw new RuntimeException("系统内置状态不可删除");
        }
        Dict dict = dictMapper.selectById(id);
        if (dict == null) {
            throw new RuntimeException("状态不存在");
        }
        LambdaQueryWrapper<Todo> todoWrapper = new LambdaQueryWrapper<>();
        todoWrapper.eq(Todo::getStatusId, id);
        Long count = todoMapper.selectCount(todoWrapper);
        if (count > 0) {
            throw new RuntimeException("该状态下有待办事项，无法删除");
        }
        dictMapper.deleteById(id);
    }

    @Override
    public AllDictVO getAllDict() {
        AllDictVO allDictVO = new AllDictVO();
        allDictVO.setCategoryList(getCategoryList());
        allDictVO.setImportanceList(getImportanceList());
        allDictVO.setStatusList(getStatusList());
        return allDictVO;
    }

    private DictVO convertToVO(Dict dict) {
        DictVO vo = new DictVO();
        vo.setId(dict.getId());
        vo.setName(dict.getRemark());
        return vo;
    }
}
