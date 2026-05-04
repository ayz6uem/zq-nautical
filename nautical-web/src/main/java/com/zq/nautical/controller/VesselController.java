package com.zq.nautical.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.nautical.common.result.Result;
import com.zq.nautical.entity.Vessel;
import com.zq.nautical.entity.enums.VesselStatus;
import com.zq.nautical.service.VesselService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "船舶管理", description = "船舶信息管理接口")
@RestController
@RequestMapping("/api/vessels")
@RequiredArgsConstructor
public class VesselController {

    private final VesselService vesselService;

    @Operation(summary = "获取船舶列表", description = "分页查询船舶列表")
    @GetMapping
    public Result<Page<Vessel>> list(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "船舶名称") @RequestParam(required = false) String name,
            @Parameter(description = "船舶状态") @RequestParam(required = false) VesselStatus status) {
        return Result.success(vesselService.listPage(page, size, name, status));
    }

    @Operation(summary = "获取所有船舶", description = "获取所有船舶列表")
    @GetMapping("/all")
    public Result<List<Vessel>> listAll() {
        return Result.success(vesselService.listAll());
    }

    @Operation(summary = "获取船舶详情", description = "根据ID获取船舶详情")
    @GetMapping("/{id}")
    public Result<Vessel> getById(@Parameter(description = "船舶ID") @PathVariable Long id) {
        return Result.success(vesselService.getById(id));
    }

    @Operation(summary = "获取船舶当前位置", description = "获取船舶最新的位置信息")
    @GetMapping("/{id}/position")
    public Result<Object> getPosition(@Parameter(description = "船舶ID") @PathVariable Long id) {
        return Result.success(vesselService.getCurrentPosition(id));
    }

    @Operation(summary = "创建船舶", description = "创建新的船舶信息")
    @PostMapping
    public Result<Vessel> create(@RequestBody Vessel vessel) {
        return Result.success(vesselService.create(vessel));
    }

    @Operation(summary = "更新船舶", description = "更新船舶信息")
    @PutMapping("/{id}")
    public Result<Vessel> update(@PathVariable Long id, @RequestBody Vessel vessel) {
        vessel.setId(id);
        return Result.success(vesselService.update(vessel));
    }

    @Operation(summary = "删除船舶", description = "根据ID删除船舶")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        vesselService.delete(id);
        return Result.success();
    }
}
