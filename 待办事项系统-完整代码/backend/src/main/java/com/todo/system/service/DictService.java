package com.todo.system.service;

import com.todo.system.vo.AllDictVO;
import com.todo.system.vo.DictVO;
import java.util.List;

public interface DictService {
    List<DictVO> getCategoryList();
    DictVO addCategory(String name);
    DictVO updateCategory(Integer id, String name);
    void deleteCategory(Integer id);

    List<DictVO> getImportanceList();
    DictVO addImportance(String name);
    DictVO updateImportance(Integer id, String name);
    void deleteImportance(Integer id);

    List<DictVO> getStatusList();
    DictVO addStatus(String name);
    DictVO updateStatus(Integer id, String name);
    void deleteStatus(Integer id);

    AllDictVO getAllDict();
}
