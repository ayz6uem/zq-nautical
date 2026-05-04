package com.zq.nautical.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.nautical.common.result.Result;
import com.zq.nautical.dto.VoyageDTO;
import com.zq.nautical.entity.LogEntry;
import com.zq.nautical.entity.PortCall;
import com.zq.nautical.entity.Voyage;
import com.zq.nautical.entity.enums.VoyageStatus;
import com.zq.nautical.service.LogEntryService;
import com.zq.nautical.service.PortCallService;
import com.zq.nautical.service.VoyageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "航次管理", description = "航次信息管理接口")
@RestController
@RequestMapping("/api/voyages")
@RequiredArgsConstructor
public class VoyageController {

    private final VoyageService voyageService;
    private final LogEntryService logEntryService;
    private final PortCallService portCallService;

    @Operation(summary = "获取航次列表", description = "分页查询航次列表")
    @GetMapping
    public Result<Page<Voyage>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long vesselId,
            @RequestParam(required = false) VoyageStatus status) {
        return Result.success(voyageService.listPage(page, size, vesselId, status));
    }

    @Operation(summary = "获取活跃航次", description = "获取所有进行中的航次")
    @GetMapping("/active")
    public Result<List<Voyage>> listActive() {
        return Result.success(voyageService.listActiveVoyages());
    }

    @Operation(summary = "获取航次详情", description = "根据ID获取航次详情")
    @GetMapping("/{id}")
    public Result<Voyage> getById(@PathVariable Long id) {
        return Result.success(voyageService.getById(id));
    }

    @Operation(summary = "创建航次", description = "创建新的航次")
    @PostMapping
    public Result<Voyage> create(@Valid @RequestBody VoyageDTO dto) {
        return Result.success(voyageService.create(dto));
    }

    @Operation(summary = "更新航次状态", description = "更新航次的状态")
    @PutMapping("/{id}/status")
    public Result<Voyage> updateStatus(@PathVariable Long id, @RequestParam VoyageStatus status) {
        return Result.success(voyageService.updateStatus(id, status));
    }

    @Operation(summary = "取消航次", description = "取消指定的航次")
    @DeleteMapping("/{id}")
    public Result<Void> cancel(@PathVariable Long id) {
        voyageService.cancel(id);
        return Result.success();
    }

    @Operation(summary = "获取航次日志列表", description = "获取指定航次的所有日志记录")
    @GetMapping("/{id}/log-entries")
    public Result<List<LogEntry>> getLogEntries(@PathVariable Long id) {
        return Result.success(logEntryService.listByVoyageId(id));
    }

    @Operation(summary = "获取航次港口停靠列表", description = "获取指定航次的所有港口停靠记录")
    @GetMapping("/{id}/port-calls")
    public Result<List<PortCall>> getPortCalls(@PathVariable Long id) {
        return Result.success(portCallService.listByVoyageId(id));
    }

    @Operation(summary = "获取船舶历史航迹", description = "获取指定船舶的历史航迹（GeoJSON格式）")
    @GetMapping("/vessel/{vesselId}/track")
    public Result<String> getVesselTrack(@PathVariable Long vesselId) {
        return Result.success(voyageService.getVesselTrack(vesselId));
    }
}
