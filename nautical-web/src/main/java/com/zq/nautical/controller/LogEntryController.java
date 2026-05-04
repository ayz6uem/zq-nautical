package com.zq.nautical.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.nautical.common.result.Result;
import com.zq.nautical.dto.LogEntryDTO;
import com.zq.nautical.entity.LogEntry;
import com.zq.nautical.service.LogEntryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "航海日志", description = "航海日志录入与查询接口")
@RestController
@RequestMapping("/api/voyages/{voyageId}/log-entries")
@RequiredArgsConstructor
public class LogEntryController {

    private final LogEntryService logEntryService;

    @Operation(summary = "获取日志列表", description = "分页查询航海日志列表")
    @GetMapping
    public Result<Page<LogEntry>> list(
            @PathVariable Long voyageId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long vesselId) {
        return Result.success(logEntryService.listPage(page, size, voyageId, vesselId));
    }

    @Operation(summary = "获取日志详情", description = "根据ID获取日志详情")
    @GetMapping("/{id}")
    public Result<LogEntry> getById(@PathVariable Long voyageId, @PathVariable Long id) {
        return Result.success(logEntryService.getById(id));
    }

    @Operation(summary = "创建日志记录", description = "创建新的航海日志记录（4小时间隔校验）")
    @PostMapping
    public Result<LogEntry> create(@PathVariable Long voyageId, @Valid @RequestBody LogEntryDTO dto) {
        dto.setVoyageId(voyageId);
        return Result.success(logEntryService.create(dto));
    }
}
