package com.zq.nautical.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.nautical.common.exception.BusinessException;
import com.zq.nautical.common.exception.ErrorCode;
import com.zq.nautical.entity.LogEntry;
import com.zq.nautical.entity.Vessel;
import com.zq.nautical.entity.enums.VesselStatus;
import com.zq.nautical.mapper.LogEntryMapper;
import com.zq.nautical.mapper.VesselMapper;
import com.zq.nautical.service.VesselService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VesselServiceImpl implements VesselService {

    private final VesselMapper vesselMapper;
    private final LogEntryMapper logEntryMapper;

    @Override
    public Vessel getById(Long id) {
        Vessel vessel = vesselMapper.selectById(id);
        if (vessel == null) {
            throw new BusinessException(ErrorCode.VESSEL_NOT_FOUND);
        }
        return vessel;
    }

    @Override
    public Page<Vessel> listPage(int page, int size, String name, VesselStatus status) {
        Page<Vessel> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Vessel> wrapper = new LambdaQueryWrapper<>();
        if (name != null && !name.isBlank()) {
            wrapper.like(Vessel::getName, name);
        }
        if (status != null) {
            wrapper.eq(Vessel::getStatus, status);
        }
        wrapper.orderByDesc(Vessel::getId);
        return vesselMapper.selectPage(pageParam, wrapper);
    }

    @Override
    @Cacheable(value = "vessels", key = "'all'")
    public List<Vessel> listAll() {
        return vesselMapper.selectList(null);
    }

    @Override
    public Vessel create(Vessel vessel) {
        vesselMapper.insert(vessel);
        return vessel;
    }

    @Override
    public Vessel update(Vessel vessel) {
        getById(vessel.getId());
        vesselMapper.updateById(vessel);
        return vessel;
    }

    @Override
    public void delete(Long id) {
        getById(id);
        vesselMapper.deleteById(id);
    }

    @Override
    public Object getCurrentPosition(Long vesselId) {
        LogEntry lastEntry = logEntryMapper.findLastByVesselId(vesselId);
        if (lastEntry != null) {
            return lastEntry.getPosition();
        }
        return null;
    }
}
