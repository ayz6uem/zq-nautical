package com.zq.nautical.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.nautical.dto.LogEntryDTO;
import com.zq.nautical.entity.LogEntry;

import java.util.List;

public interface LogEntryService {

    LogEntry getById(Long id);

    Page<LogEntry> listPage(int page, int size, Long voyageId, Long vesselId);

    List<LogEntry> listByVoyageId(Long voyageId);

    LogEntry create(LogEntryDTO dto);

    void validateLogFrequency(Long vesselId, java.time.LocalDateTime entryTime);

    boolean checkHeavyWeather(Integer windForce);
}
