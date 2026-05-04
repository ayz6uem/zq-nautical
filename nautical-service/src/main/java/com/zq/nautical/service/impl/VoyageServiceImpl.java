package com.zq.nautical.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.nautical.common.exception.BusinessException;
import com.zq.nautical.common.exception.ErrorCode;
import com.zq.nautical.common.util.PositionUtils;
import com.zq.nautical.dto.VoyageDTO;
import com.zq.nautical.entity.LogEntry;
import com.zq.nautical.entity.Vessel;
import com.zq.nautical.entity.Voyage;
import com.zq.nautical.entity.enums.VoyageStatus;
import com.zq.nautical.mapper.LogEntryMapper;
import com.zq.nautical.mapper.VesselMapper;
import com.zq.nautical.mapper.VoyageMapper;
import com.zq.nautical.service.VoyageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VoyageServiceImpl implements VoyageService {

    private final VoyageMapper voyageMapper;
    private final VesselMapper vesselMapper;
    private final LogEntryMapper logEntryMapper;

    @Override
    public Voyage getById(Long id) {
        Voyage voyage = voyageMapper.selectById(id);
        if (voyage == null) {
            throw new BusinessException(ErrorCode.VOYAGE_NOT_FOUND);
        }
        return voyage;
    }

    @Override
    public Page<Voyage> listPage(int page, int size, Long vesselId, VoyageStatus status) {
        Page<Voyage> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Voyage> wrapper = new LambdaQueryWrapper<>();
        if (vesselId != null) {
            wrapper.eq(Voyage::getVesselId, vesselId);
        }
        if (status != null) {
            wrapper.eq(Voyage::getStatus, status);
        }
        wrapper.orderByDesc(Voyage::getDepartureTime);
        return voyageMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public List<Voyage> listByVesselId(Long vesselId) {
        return voyageMapper.findByVesselId(vesselId);
    }

    @Override
    public List<Voyage> listActiveVoyages() {
        return voyageMapper.findActiveVoyages();
    }

    @Override
    @Transactional
    public Voyage create(VoyageDTO dto) {
        Vessel vessel = vesselMapper.selectById(dto.getVesselId());
        if (vessel == null) {
            throw new BusinessException(ErrorCode.VESSEL_NOT_FOUND);
        }
        Voyage voyage = new Voyage();
        voyage.setVesselId(dto.getVesselId());
        voyage.setVoyageNo(dto.getVoyageNo());
        voyage.setDeparturePort(dto.getDeparturePort());
        voyage.setArrivalPort(dto.getArrivalPort());
        voyage.setDepartureTime(dto.getDepartureTime());
        voyage.setEstimatedArrival(dto.getEstimatedArrival());
        voyage.setDistance(dto.getDistance());
        voyage.setCargoType(dto.getCargoType());
        voyage.setCargoWeight(dto.getCargoWeight());
        voyage.setStatus(dto.getStatus() != null ? dto.getStatus() : VoyageStatus.PLANNED);
        voyage.setCaptainId(dto.getCaptainId());
        voyageMapper.insert(voyage);
        return voyage;
    }

    @Override
    @Transactional
    public Voyage updateStatus(Long id, VoyageStatus status) {
        Voyage voyage = getById(id);
        validateStatusTransition(voyage.getStatus(), status);
        voyage.setStatus(status);
        voyageMapper.updateById(voyage);
        return voyage;
    }

    @Override
    @Transactional
    public void cancel(Long id) {
        updateStatus(id, VoyageStatus.CANCELLED);
    }

    @Override
    public String getVesselTrack(Long vesselId) {
        List<LogEntry> entries = logEntryMapper.findByVesselId(vesselId);
        List<JSONObject> positions = new ArrayList<>();
        for (LogEntry entry : entries) {
            if (entry.getPosition() != null) {
                positions.add((JSONObject) entry.getPosition());
            }
        }
        return PositionUtils.createGeoJsonLineString(positions);
    }

    private void validateStatusTransition(VoyageStatus currentStatus, VoyageStatus newStatus) {
        if (currentStatus == VoyageStatus.COMPLETED || currentStatus == VoyageStatus.CANCELLED) {
            throw new BusinessException(ErrorCode.VOYAGE_STATUS_INVALID);
        }
        if (currentStatus == VoyageStatus.PLANNED) {
            if (newStatus != VoyageStatus.IN_PROGRESS && newStatus != VoyageStatus.CANCELLED) {
                throw new BusinessException(ErrorCode.VOYAGE_STATUS_INVALID);
            }
        }
        if (currentStatus == VoyageStatus.IN_PROGRESS) {
            if (newStatus != VoyageStatus.COMPLETED && newStatus != VoyageStatus.CANCELLED) {
                throw new BusinessException(ErrorCode.VOYAGE_STATUS_INVALID);
            }
        }
    }
}
