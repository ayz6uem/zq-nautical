package com.zq.nautical.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.nautical.common.result.Result;
import com.zq.nautical.dto.NoonReportDTO;
import com.zq.nautical.entity.NoonReport;
import com.zq.nautical.service.NoonReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "中午报", description = "每日中午报录入与查询接口")
@RestController
@RequestMapping("/api/voyages/{voyageId}/noon-report")
@RequiredArgsConstructor
public class NoonReportController {

    private final NoonReportService noonReportService;

    @Operation(summary = "获取中午报列表", description = "分页查询中午报列表")
    @GetMapping
    public Result<Page<NoonReport>> list(
            @PathVariable Long voyageId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(noonReportService.listPage(page, size, voyageId));
    }

    @Operation(summary = "获取最新中午报", description = "获取指定航次的最新中午报")
    @GetMapping("/latest")
    public Result<NoonReport> getLatest(@PathVariable Long voyageId) {
        return Result.success(noonReportService.getLastReport(voyageId));
    }

    @Operation(summary = "提交中午报", description = "提交每日中午报（每日只能提交一次）")
    @PostMapping
    public Result<NoonReport> create(@PathVariable Long voyageId, @Valid @RequestBody NoonReportDTO dto) {
        dto.setVoyageId(voyageId);
        return Result.success(noonReportService.create(dto));
    }
}
