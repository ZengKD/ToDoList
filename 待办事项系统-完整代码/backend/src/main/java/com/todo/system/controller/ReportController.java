package com.todo.system.controller;

import com.todo.system.common.Result;
import com.todo.system.dto.ReportDTO;
import com.todo.system.service.ReportService;
import com.todo.system.vo.ReportVO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/report")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @PostMapping("/generate")
    public Result<ReportVO> generateReport(@Valid @RequestBody ReportDTO reportDTO) {
        ReportVO reportVO = reportService.generateReport(reportDTO);
        return Result.success("生成成功", reportVO);
    }
}