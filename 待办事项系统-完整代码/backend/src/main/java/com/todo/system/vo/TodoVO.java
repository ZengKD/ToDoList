package com.todo.system.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TodoVO {
    private Integer id;
    private String content;
    private LocalDateTime createTime;
    private LocalDateTime completeTime;
    private Integer categoryId;
    private String categoryName;
    private Integer importanceId;
    private String importanceName;
    private Integer statusId;
    private String statusName;
}
