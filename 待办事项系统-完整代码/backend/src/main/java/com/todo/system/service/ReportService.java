package com.todo.system.service;

import com.todo.system.dto.ReportDTO;
import com.todo.system.vo.ReportVO;

public interface ReportService {
    ReportVO generateReport(ReportDTO reportDTO);
}