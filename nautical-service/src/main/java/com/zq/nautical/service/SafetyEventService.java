package com.zq.nautical.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.nautical.dto.SafetyEventDTO;
import com.zq.nautical.entity.SafetyEvent;

import java.util.List;

public interface SafetyEventService {

    SafetyEvent getById(Long id);

    Page<SafetyEvent> listPage(int page, int size, Long vesselId, Long voyageId);

    List<SafetyEvent> listByVesselId(Long vesselId);

    List<SafetyEvent> listOpenEvents();

    SafetyEvent create(SafetyEventDTO dto);

    void validateReportTiming(com.zq.nautical.entity.enums.SafetyEventSeverity severity, java.time.LocalDateTime eventTime, java.time.LocalDateTime reportedAt);

    SafetyEvent updateStatus(Long id, com.zq.nautical.entity.enums.SafetyEventStatus status);
}
