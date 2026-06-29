package com.todo.system.vo;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class TodoStatisticsVO {

    private Integer totalCount;

    private Integer completedCount;

    private Double completionRate;

    private Map<String, Integer> categoryDistribution;

    private Map<String, Integer> importanceDistribution;

    private Map<String, Integer> statusDistribution;

    private List<String> completedContents;

    private List<String> pendingContents;
}