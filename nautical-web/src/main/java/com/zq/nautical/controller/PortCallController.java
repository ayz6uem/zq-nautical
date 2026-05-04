package com.zq.nautical.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.nautical.common.result.Result;
import com.zq.nautical.dto.PortCallDTO;
import com.zq.nautical.entity.PortCall;
import com.zq.nautical.service.PortCallService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@Tag(name = "港口停靠", description = "港口停靠记录管理接口")
@RestController
@RequestMapping("/api/voyages/{voyageId}/port-calls")
@RequiredArgsConstructor
public class PortCallController {

    private final PortCallService portCallService;

    @Operation(summary = "获取港口停靠列表", description = "分页查询港口停靠记录")
    @GetMapping
    public Result<Page<PortCall>> list(
            @PathVariable Long voyageId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(portCallService.listPage(page, size, voyageId));
    }

    @Operation(summary = "获取港口停靠详情", description = "根据ID获取港口停靠详情")
    @GetMapping("/{id}")
    public Result<PortCall> getById(@PathVariable Long voyageId, @PathVariable Long id) {
        return Result.success(portCallService.getById(id));
    }

    @Operation(summary = "记录港口停靠", description = "创建新的港口停靠记录（进港）")
    @PostMapping
    public Result<PortCall> create(@PathVariable Long voyageId, @Valid @RequestBody PortCallDTO dto) {
        dto.setVoyageId(voyageId);
        return Result.success(portCallService.create(dto));
    }

    @Operation(summary = "记录离港", description = "记录港口离港时间")
    @PutMapping("/{id}/depart")
    public Result<PortCall> recordDeparture(
            @PathVariable Long voyageId,
            @PathVariable Long id,
            @RequestParam(required = false) LocalDateTime departureTime) {
        return Result.success(portCallService.recordDeparture(id, departureTime));
    }
}
