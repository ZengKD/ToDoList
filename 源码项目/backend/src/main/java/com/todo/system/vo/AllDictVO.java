package com.todo.system.vo;

import lombok.Data;
import java.util.List;

@Data
public class AllDictVO {
    private List<DictVO> categoryList;
    private List<DictVO> importanceList;
    private List<DictVO> statusList;
}
