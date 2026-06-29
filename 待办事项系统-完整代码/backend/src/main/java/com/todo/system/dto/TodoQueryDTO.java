package com.todo.system.dto;

import lombok.Data;

@Data
public class TodoQueryDTO {
    private Integer pageNum = 1;
    private Integer pageSize = 10;
    private Integer categoryId;
    private Integer statusId;
    private Integer importanceId;
    private String keyword;
    private String sortOrder = "desc";
    private String sortField = "createTime";
}
