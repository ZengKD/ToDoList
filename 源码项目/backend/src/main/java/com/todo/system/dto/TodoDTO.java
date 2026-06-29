package com.todo.system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TodoDTO {
    @NotBlank(message = "待办内容不能为空")
    private String content;

    @NotNull(message = "分类ID不能为空")
    private Integer categoryId;

    @NotNull(message = "重要程度ID不能为空")
    private Integer importanceId;

    private Integer statusId;
}
