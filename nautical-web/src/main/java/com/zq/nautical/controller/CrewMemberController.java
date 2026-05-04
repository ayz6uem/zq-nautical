package com.zq.nautical.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.nautical.common.result.Result;
import com.zq.nautical.entity.CrewMember;
import com.zq.nautical.entity.enums.CrewStatus;
import com.zq.nautical.service.CrewMemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "船员管理", description = "船员信息管理接口")
@RestController
@RequestMapping("/api/vessels/{vesselId}/crew")
@RequiredArgsConstructor
public class CrewMemberController {

    private final CrewMemberService crewMemberService;

    @Operation(summary = "获取船员列表", description = "分页查询船员列表")
    @GetMapping
    public Result<Page<CrewMember>> list(
            @PathVariable Long vesselId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) CrewStatus status) {
        return Result.success(crewMemberService.listPage(page, size, vesselId, status));
    }

    @Operation(summary = "获取证书即将到期船员", description = "获取所有证书即将到期的船员（90天内）")
    @GetMapping("/certificate-expiring")
    public Result<List<CrewMember>> listCertificateExpiring() {
        return Result.success(crewMemberService.listCertificateExpiring());
    }

    @Operation(summary = "获取船员详情", description = "根据ID获取船员详情")
    @GetMapping("/{id}")
    public Result<CrewMember> getById(@PathVariable Long vesselId, @PathVariable Long id) {
        return Result.success(crewMemberService.getById(id));
    }

    @Operation(summary = "添加船员", description = "添加新船员")
    @PostMapping
    public Result<CrewMember> create(@PathVariable Long vesselId, @RequestBody CrewMember crew) {
        crew.setVesselId(vesselId);
        return Result.success(crewMemberService.create(crew));
    }

    @Operation(summary = "更新船员信息", description = "更新船员信息")
    @PutMapping("/{id}")
    public Result<CrewMember> update(@PathVariable Long vesselId, @PathVariable Long id, @RequestBody CrewMember crew) {
        crew.setId(id);
        crew.setVesselId(vesselId);
        return Result.success(crewMemberService.update(crew));
    }

    @Operation(summary = "删除船员", description = "根据ID删除船员")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long vesselId, @PathVariable Long id) {
        crewMemberService.delete(id);
        return Result.success();
    }
}
