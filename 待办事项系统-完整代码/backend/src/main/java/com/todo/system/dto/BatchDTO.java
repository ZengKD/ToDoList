package com.todo.system.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import java.util.List;

@Data
public class BatchDTO {
    @NotEmpty(message = "ID列表不能为空")
    private List<Integer> ids;
}
