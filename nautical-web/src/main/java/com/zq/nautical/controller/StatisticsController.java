package com.zq.nautical.controller;

import com.zq.nautical.common.result.Result;
import com.zq.nautical.dto.StatisticsDTO;
import com.zq.nautical.service.StatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Tag(name = "数据统计", description = "航行数据统计与导出接口")
@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    @Operation(summary = "获取总体统计数据", description = "获取系统总体统计数据")
    @GetMapping
    public Result<StatisticsDTO> getStatistics() {
        return Result.success(statisticsService.getOverallStatistics());
    }

    @Operation(summary = "导出航次报告", description = "导出指定航次的Excel报告（使用EasyExcel）")
    @GetMapping("/voyage/{voyageId}/export")
    public ResponseEntity<byte[]> exportVoyageReport(@PathVariable Long voyageId) {
        byte[] data = statisticsService.exportVoyageReport(voyageId);
        String filename = "voyage_report_" + voyageId + ".xlsx";
        String encodedFilename = URLEncoder.encode(filename, StandardCharsets.UTF_8);
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedFilename)
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(data);
    }
}
