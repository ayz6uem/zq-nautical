package com.zq.nautical.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.nautical.common.result.Result;
import com.zq.nautical.entity.MaintenanceRecord;
import com.zq.nautical.service.MaintenanceRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Tag(name = "维护保养", description = "维护保养记录管理接口")
@RestController
@RequestMapping("/api/maintenance")
@RequiredArgsConstructor
public class MaintenanceController {

    private final MaintenanceRecordService maintenanceRecordService;

    @Operation(summary = "获取维护记录列表", description = "分页查询维护保养记录")
    @GetMapping
    public Result<Page<MaintenanceRecord>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long vesselId) {
        return Result.success(maintenanceRecordService.listPage(page, size, vesselId));
    }

    @Operation(summary = "获取未完成的维护记录", description = "获取所有未完成的维护保养记录")
    @GetMapping("/open")
    public Result<List<MaintenanceRecord>> listOpen() {
        return Result.success(maintenanceRecordService.listOpenRecords());
    }

    @Operation(summary = "获取维护记录详情", description = "根据ID获取维护记录详情")
    @GetMapping("/{id}")
    public Result<MaintenanceRecord> getById(@PathVariable Long id) {
        return Result.success(maintenanceRecordService.getById(id));
    }

    @Operation(summary = "创建维护记录", description = "创建新的维护保养记录")
    @PostMapping
    public Result<MaintenanceRecord> create(@RequestBody MaintenanceRecord record) {
        return Result.success(maintenanceRecordService.create(record));
    }

    @Operation(summary = "完成维护", description = "标记维护保养为已完成")
    @PutMapping("/{id}/complete")
    public Result<MaintenanceRecord> complete(
            @PathVariable Long id,
            @RequestParam(required = false) LocalDateTime completedAt) {
        return Result.success(maintenanceRecordService.complete(id, completedAt));
    }
}
