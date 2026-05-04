package com.zq.nautical.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.nautical.common.result.Result;
import com.zq.nautical.dto.SafetyEventDTO;
import com.zq.nautical.entity.SafetyEvent;
import com.zq.nautical.entity.enums.SafetyEventStatus;
import com.zq.nautical.service.SafetyEventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "安全管理", description = "安全事件上报与管理接口")
@RestController
@RequestMapping("/api/safety-events")
@RequiredArgsConstructor
public class SafetyEventController {

    private final SafetyEventService safetyEventService;

    @Operation(summary = "获取安全事件列表", description = "分页查询安全事件列表")
    @GetMapping
    public Result<Page<SafetyEvent>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long vesselId,
            @RequestParam(required = false) Long voyageId) {
        return Result.success(safetyEventService.listPage(page, size, vesselId, voyageId));
    }

    @Operation(summary = "获取未关闭的安全事件", description = "获取所有未关闭的安全事件")
    @GetMapping("/open")
    public Result<List<SafetyEvent>> listOpen() {
        return Result.success(safetyEventService.listOpenEvents());
    }

    @Operation(summary = "获取安全事件详情", description = "根据ID获取安全事件详情")
    @GetMapping("/{id}")
    public Result<SafetyEvent> getById(@PathVariable Long id) {
        return Result.success(safetyEventService.getById(id));
    }

    @Operation(summary = "上报安全事件", description = "上报新的安全事件（重大事件需2小时内上报）")
    @PostMapping
    public Result<SafetyEvent> create(@Valid @RequestBody SafetyEventDTO dto) {
        return Result.success(safetyEventService.create(dto));
    }

    @Operation(summary = "更新安全事件状态", description = "更新安全事件的处理状态")
    @PutMapping("/{id}/status")
    public Result<SafetyEvent> updateStatus(@PathVariable Long id, @RequestParam SafetyEventStatus status) {
        return Result.success(safetyEventService.updateStatus(id, status));
    }
}
