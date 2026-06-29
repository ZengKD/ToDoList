package com.todo.system.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReportVO {

    private String content;

    private String type;

    private String dateRange;

    private LocalDateTime generateTime;
}