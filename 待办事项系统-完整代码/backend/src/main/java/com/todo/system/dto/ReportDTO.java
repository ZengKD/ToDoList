package com.todo.system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ReportDTO {

    @NotBlank(message = "报告类型不能为空")
    private String type;

    private LocalDate startDate;

    private LocalDate endDate;
}