package com.zq.nautical.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.nautical.common.constant.NauticalConstants;
import com.zq.nautical.common.exception.BusinessException;
import com.zq.nautical.common.exception.ErrorCode;
import com.zq.nautical.common.util.DateUtils;
import com.zq.nautical.common.util.PositionUtils;
import com.zq.nautical.dto.SafetyEventDTO;
import com.zq.nautical.entity.SafetyEvent;
import com.zq.nautical.entity.enums.SafetyEventSeverity;
import com.zq.nautical.entity.enums.SafetyEventStatus;
import com.zq.nautical.mapper.SafetyEventMapper;
import com.zq.nautical.service.SafetyEventService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SafetyEventServiceImpl implements SafetyEventService {

    private final SafetyEventMapper safetyEventMapper;

    @Override
    public SafetyEvent getById(Long id) {
        SafetyEvent event = safetyEventMapper.selectById(id);
        if (event == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        return event;
    }

    @Override
    public Page<SafetyEvent> listPage(int page, int size, Long vesselId, Long voyageId) {
        Page<SafetyEvent> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<SafetyEvent> wrapper = new LambdaQueryWrapper<>();
        if (vesselId != null) {
            wrapper.eq(SafetyEvent::getVesselId, vesselId);
        }
        if (voyageId != null) {
            wrapper.eq(SafetyEvent::getVoyageId, voyageId);
        }
        wrapper.orderByDesc(SafetyEvent::getReportedAt);
        return safetyEventMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public List<SafetyEvent> listByVesselId(Long vesselId) {
        return safetyEventMapper.findByVesselId(vesselId);
    }

    @Override
    public List<SafetyEvent> listOpenEvents() {
        return safetyEventMapper.findOpenEvents();
    }

    @Override
    @Transactional
    public SafetyEvent create(SafetyEventDTO dto) {
        if (dto.getReportedAt() == null) {
            dto.setReportedAt(DateUtils.nowUtc());
        }
        
        LocalDateTime eventTime = dto.getReportedAt().minusHours(1);
        
        validateReportTiming(dto.getSeverity(), eventTime, dto.getReportedAt());

        SafetyEvent event = new SafetyEvent();
        event.setVesselId(dto.getVesselId());
        event.setVoyageId(dto.getVoyageId());
        event.setEventType(dto.getEventType());
        event.setDescription(dto.getDescription());
        event.setSeverity(dto.getSeverity());
        
        if (dto.getLatitudeStr() != null && dto.getLongitudeStr() != null) {
            event.setLocation(PositionUtils.createPositionJson(dto.getLatitudeStr(), dto.getLongitudeStr()));
        }
        
        event.setActions(dto.getActions());
        event.setReportedBy(dto.getReportedBy());
        event.setReportedAt(dto.getReportedAt());
        event.setStatus(dto.getStatus() != null ? dto.getStatus() : SafetyEventStatus.REPORTED);
        
        safetyEventMapper.insert(event);
        return event;
    }

    @Override
    public void validateReportTiming(SafetyEventSeverity severity, LocalDateTime eventTime, LocalDateTime reportedAt) {
        if (severity == null || eventTime == null || reportedAt == null) {
            return;
        }
        if (severity.isMajorOrHigher()) {
            long hoursBetween = DateUtils.hoursBetween(eventTime, reportedAt);
            if (hoursBetween > NauticalConstants.SAFETY_EVENT_MAJOR_REPORT_HOURS) {
                throw new BusinessException(ErrorCode.SAFETY_EVENT_DELAY_ERROR);
            }
        }
    }

    @Override
    @Transactional
    public SafetyEvent updateStatus(Long id, SafetyEventStatus status) {
        SafetyEvent event = getById(id);
        event.setStatus(status);
        safetyEventMapper.updateById(event);
        return event;
    }
}
