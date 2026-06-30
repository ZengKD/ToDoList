package com.todo.system.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.todo.system.common.UserContext;
import com.todo.system.config.AiConfig;
import com.todo.system.dto.ReportDTO;
import com.todo.system.mapper.TodoMapper;
import com.todo.system.service.ReportService;
import com.todo.system.vo.ReportVO;
import com.todo.system.vo.TodoStatisticsVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class ReportServiceImpl implements ReportService {

    private static final Logger logger = LoggerFactory.getLogger(ReportServiceImpl.class);

    @Autowired
    private TodoMapper todoMapper;

    @Autowired
    private AiConfig aiConfig;

    @Autowired
    private RestTemplate restTemplate;

    @Override
    public ReportVO generateReport(ReportDTO reportDTO) {
        Integer userId = UserContext.getUserId();

        LocalDate[] dateRange = resolveDateRange(reportDTO.getType(), reportDTO.getStartDate(), reportDTO.getEndDate());
        LocalDate startDate = dateRange[0];
        LocalDate endDate = dateRange[1];

        TodoStatisticsVO statistics = calculateStatistics(userId, startDate, endDate);

        String prompt = buildPrompt(statistics, reportDTO.getType(), startDate, endDate);

        String reportContent = callAiApi(prompt);

        ReportVO reportVO = new ReportVO();
        reportVO.setContent(reportContent);
        reportVO.setType(reportDTO.getType());
        reportVO.setDateRange(formatDateRange(startDate, endDate));
        reportVO.setGenerateTime(LocalDateTime.now());

        return reportVO;
    }

    private LocalDate[] resolveDateRange(String type, LocalDate startDate, LocalDate endDate) {
        LocalDate today = LocalDate.now();
        if ("daily".equals(type)) {
            if (startDate != null) {
                return new LocalDate[]{startDate, startDate};
            }
            return new LocalDate[]{today, today};
        } else if ("weekly".equals(type)) {
            if (startDate != null && endDate != null) {
                return new LocalDate[]{startDate, endDate};
            }
            LocalDate monday = today.minusDays(today.getDayOfWeek().getValue() - 1);
            LocalDate sunday = monday.plusDays(6);
            return new LocalDate[]{monday, sunday};
        } else if ("monthly".equals(type)) {
            if (startDate != null && endDate != null) {
                return new LocalDate[]{startDate, endDate};
            }
            LocalDate firstDay = today.withDayOfMonth(1);
            LocalDate lastDay = today.withDayOfMonth(today.lengthOfMonth());
            return new LocalDate[]{firstDay, lastDay};
        }
        return new LocalDate[]{today, today};
    }

    private TodoStatisticsVO calculateStatistics(Integer userId, LocalDate startDate, LocalDate endDate) {
        LocalDateTime startTime = startDate.atStartOfDay();
        LocalDateTime endTime = endDate.atTime(LocalTime.MAX);

        List<Map<String, Object>> todos = todoMapper.selectByUserIdAndTimeRangeWithDict(userId, startTime, endTime);

        TodoStatisticsVO statistics = new TodoStatisticsVO();
        statistics.setTotalCount(todos.size());

        int completedCount = 0;
        Map<String, Integer> categoryMap = new HashMap<>();
        Map<String, Integer> importanceMap = new HashMap<>();
        Map<String, Integer> statusMap = new HashMap<>();
        List<String> completedContents = new ArrayList<>();
        List<String> pendingContents = new ArrayList<>();

        for (Map<String, Object> todo : todos) {
            String categoryName = (String) todo.get("categoryName");
            String importanceName = (String) todo.get("importanceName");
            String statusName = (String) todo.get("statusName");
            Integer statusId = ((Number) todo.get("状态ID")).intValue();

            if (categoryName == null) categoryName = "未知分类";
            if (importanceName == null) importanceName = "未知重要程度";
            if (statusName == null) statusName = "未知状态";

            categoryMap.merge(categoryName, 1, Integer::sum);
            importanceMap.merge(importanceName, 1, Integer::sum);
            statusMap.merge(statusName, 1, Integer::sum);

            if (statusId == 3) {
                completedCount++;
                String content = (String) todo.get("待办内容");
                if (content != null) {
                    completedContents.add(content);
                }
            } else {
                String content = (String) todo.get("待办内容");
                if (content != null) {
                    pendingContents.add(content);
                }
            }
        }

        statistics.setCompletedCount(completedCount);
        double completionRate = todos.isEmpty() ? 0 : (completedCount * 100.0 / todos.size());
        statistics.setCompletionRate(Math.round(completionRate * 100.0) / 100.0);
        statistics.setCategoryDistribution(categoryMap);
        statistics.setImportanceDistribution(importanceMap);
        statistics.setStatusDistribution(statusMap);
        statistics.setCompletedContents(completedContents);
        statistics.setPendingContents(pendingContents);

        return statistics;
    }

    private String buildPrompt(TodoStatisticsVO statistics, String type, LocalDate startDate, LocalDate endDate) {
        String reportType = "日报";
        if ("weekly".equals(type)) reportType = "周报";
        if ("monthly".equals(type)) reportType = "月报";

        StringBuilder prompt = new StringBuilder();
        prompt.append("请根据以下待办事项统计数据，帮我生成一份").append(reportType).append("。\n\n");
        prompt.append("【时间范围】").append(formatDateRange(startDate, endDate)).append("\n\n");
        prompt.append("【统计数据】\n");
        prompt.append("- 总任务数：").append(statistics.getTotalCount()).append("项\n");
        prompt.append("- 已完成：").append(statistics.getCompletedCount()).append("项\n");
        prompt.append("- 完成率：").append(String.format("%.1f%%", statistics.getCompletionRate())).append("\n\n");

        if (!statistics.getCategoryDistribution().isEmpty()) {
            prompt.append("【分类分布】\n");
            statistics.getCategoryDistribution().forEach((k, v) -> {
                prompt.append("- ").append(k).append("：").append(v).append("项\n");
            });
            prompt.append("\n");
        }

        if (!statistics.getImportanceDistribution().isEmpty()) {
            prompt.append("【重要程度分布】\n");
            statistics.getImportanceDistribution().forEach((k, v) -> {
                prompt.append("- ").append(k).append("：").append(v).append("项\n");
            });
            prompt.append("\n");
        }

        if (!statistics.getStatusDistribution().isEmpty()) {
            prompt.append("【状态分布】\n");
            statistics.getStatusDistribution().forEach((k, v) -> {
                prompt.append("- ").append(k).append("：").append(v).append("项\n");
            });
            prompt.append("\n");
        }

        if (!statistics.getCompletedContents().isEmpty()) {
            prompt.append("【已完成事项】\n");
            for (int i = 0; i < statistics.getCompletedContents().size(); i++) {
                prompt.append((i + 1)).append(". ").append(statistics.getCompletedContents().get(i)).append("\n");
            }
            prompt.append("\n");
        }

        if (!statistics.getPendingContents().isEmpty()) {
            prompt.append("【待处理事项】\n");
            for (int i = 0; i < statistics.getPendingContents().size(); i++) {
                prompt.append((i + 1)).append(". ").append(statistics.getPendingContents().get(i)).append("\n");
            }
            prompt.append("\n");
        }

        prompt.append("【要求】\n");
        prompt.append("1. 报告要有标题、概述、详细分析和总结建议\n");
        prompt.append("2. 语气要专业、积极、有建设性\n");
        prompt.append("3. 字数控制在200-500字之间\n");
        prompt.append("4. 如果数据不足，可以适当给出建议");

        return prompt.toString();
    }

    private String callAiApi(String prompt) {
        if ("doubao".equalsIgnoreCase(aiConfig.getProvider())) {
            return callDoubaoApi(prompt);
        }
        throw new RuntimeException("不支持的AI Provider: " + aiConfig.getProvider());
    }

    private String callDoubaoApi(String prompt) {
        try {
            logger.info("开始调用豆包API, model={}, baseUrl={}", aiConfig.getModel(), aiConfig.getBaseUrl());
            logger.info("API Key exists: {}", aiConfig.getApiKey() != null && !aiConfig.getApiKey().isEmpty());

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", aiConfig.getModel());

            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(Map.of("role", "system", "content", "你是一个专业的工作效率分析助手，擅长根据待办事项数据生成专业的日报、周报和月报。"));
            messages.add(Map.of("role", "user", "content", prompt));
            requestBody.put("messages", messages);
            requestBody.put("temperature", 0.7);
            requestBody.put("max_tokens", 1000);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + aiConfig.getApiKey());

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            logger.info("发送请求: {}", JSON.toJSONString(requestBody));

            String response = restTemplate.postForObject(aiConfig.getBaseUrl(), entity, String.class);

            logger.info("收到响应: {}", response);

            JSONObject jsonResponse = JSON.parseObject(response);

            if (jsonResponse.containsKey("choices") && !jsonResponse.getJSONArray("choices").isEmpty()) {
                JSONObject choice = jsonResponse.getJSONArray("choices").getJSONObject(0);
                if (choice.containsKey("message")) {
                    String content = choice.getJSONObject("message").getString("content");
                    logger.info("提取到报告内容, 长度={}", content != null ? content.length() : 0);
                    return content;
                }
            }

            String errorInfo = jsonResponse.containsKey("error") ? jsonResponse.getJSONObject("error").getString("message") : "未知错误";
            logger.error("豆包API响应格式异常: {}", errorInfo);
            throw new RuntimeException("豆包API响应格式异常: " + errorInfo);

        } catch (Exception e) {
            logger.error("AI报告生成失败: {}", e.getMessage(), e);
            throw new RuntimeException("AI报告生成失败: " + e.getMessage());
        }
    }

    private String formatDateRange(LocalDate startDate, LocalDate endDate) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy年MM月dd日");
        if (startDate.equals(endDate)) {
            return startDate.format(formatter);
        }
        return startDate.format(formatter) + " ~ " + endDate.format(formatter);
    }
}