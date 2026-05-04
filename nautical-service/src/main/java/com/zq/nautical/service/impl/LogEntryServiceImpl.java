package com.zq.nautical.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zq.nautical.common.constant.NauticalConstants;
import com.zq.nautical.common.exception.BusinessException;
import com.zq.nautical.common.exception.ErrorCode;
import com.zq.nautical.common.util.DateUtils;
import com.zq.nautical.common.util.PositionUtils;
import com.zq.nautical.dto.LogEntryDTO;
import com.zq.nautical.entity.LogEntry;
import com.zq.nautical.entity.SafetyEvent;
import com.zq.nautical.entity.enums.SafetyEventSeverity;
import com.zq.nautical.entity.enums.SafetyEventStatus;
import com.zq.nautical.entity.enums.SafetyEventType;
import com.zq.nautical.mapper.LogEntryMapper;
import com.zq.nautical.mapper.SafetyEventMapper;
import com.zq.nautical.service.LogEntryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class LogEntryServiceImpl implements LogEntryService {

    private final LogEntryMapper logEntryMapper;
    private final SafetyEventMapper safetyEventMapper;

    @Override
    public LogEntry getById(Long id) {
        LogEntry entry = logEntryMapper.selectById(id);
        if (entry == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        return entry;
    }

    @Override
    public Page<LogEntry> listPage(int page, int size, Long voyageId, Long vesselId) {
        Page<LogEntry> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<LogEntry> wrapper = new LambdaQueryWrapper<>();
        if (voyageId != null) {
            wrapper.eq(LogEntry::getVoyageId, voyageId);
        }
        if (vesselId != null) {
            wrapper.eq(LogEntry::getVesselId, vesselId);
        }
        wrapper.orderByDesc(LogEntry::getEntryDate).orderByDesc(LogEntry::getEntryTime);
        return logEntryMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public List<LogEntry> listByVoyageId(Long voyageId) {
        return logEntryMapper.findByVoyageId(voyageId);
    }

    @Override
    @Transactional
    public LogEntry create(LogEntryDTO dto) {
        LocalDateTime entryTime = LocalDateTime.of(dto.getEntryDate(), dto.getEntryTime());
        
        validateLogFrequency(dto.getVesselId(), entryTime);
        
        if (checkHeavyWeather(dto.getWindForce())) {
            log.warn("Heavy weather detected: wind force = {}", dto.getWindForce());
            createHeavyWeatherSafetyEvent(dto);
        }

        LogEntry entry = new LogEntry();
        entry.setVoyageId(dto.getVoyageId());
        entry.setVesselId(dto.getVesselId());
        entry.setEntryDate(dto.getEntryDate());
        entry.setEntryTime(dto.getEntryTime());
        entry.setEntryType(dto.getEntryType());
        
        if (dto.getLatitudeStr() != null && dto.getLongitudeStr() != null) {
            entry.setPosition(PositionUtils.createPositionJson(dto.getLatitudeStr(), dto.getLongitudeStr()));
        }
        
        entry.setCourse(dto.getCourse());
        entry.setSpeed(dto.getSpeed());
        entry.setHeading(dto.getHeading());
        entry.setWindDirection(dto.getWindDirection());
        entry.setWindForce(dto.getWindForce());
        entry.setSeaState(dto.getSeaState());
        entry.setVisibility(dto.getVisibility());
        entry.setBarometricPressure(dto.getBarometricPressure());
        entry.setTemperature(dto.getTemperature());
        entry.setSeaWaterTemperature(dto.getSeaWaterTemperature());
        entry.setWeatherDescription(dto.getWeatherDescription());
        entry.setEngineRpm(dto.getEngineRpm());
        entry.setFuelConsumption(dto.getFuelConsumption());
        entry.setCargoStatus(dto.getCargoStatus());
        entry.setSafetyNotes(dto.getSafetyNotes());
        entry.setAbnormalEvents(dto.getAbnormalEvents());
        entry.setRecordedBy(dto.getRecordedBy());
        entry.setCreatedAt(DateUtils.nowUtc());
        
        logEntryMapper.insert(entry);
        return entry;
    }

    @Override
    public void validateLogFrequency(Long vesselId, LocalDateTime entryTime) {
        LogEntry lastEntry = logEntryMapper.findLastByVesselId(vesselId);
        if (lastEntry == null) {
            return;
        }
        LocalDateTime lastEntryTime = LocalDateTime.of(lastEntry.getEntryDate(), lastEntry.getEntryTime());
        long hoursBetween = DateUtils.hoursBetween(lastEntryTime, entryTime);
        if (hoursBetween < NauticalConstants.LOG_ENTRY_MIN_INTERVAL.toHours()) {
            throw new BusinessException(ErrorCode.LOG_ENTRY_FREQUENCY_ERROR);
        }
    }

    @Override
    public boolean checkHeavyWeather(Integer windForce) {
        return windForce != null && windForce >= NauticalConstants.HEAVY_WEATHER_WIND_FORCE_THRESHOLD;
    }

    private void createHeavyWeatherSafetyEvent(LogEntryDTO dto) {
        SafetyEvent event = new SafetyEvent();
        event.setVesselId(dto.getVesselId());
        event.setVoyageId(dto.getVoyageId());
        event.setEventType(SafetyEventType.HEAVY_WEATHER);
        event.setDescription(String.format("恶劣天气预警：风力等级 %d 级", dto.getWindForce()));
        event.setSeverity(dto.getWindForce() >= 10 ? SafetyEventSeverity.MAJOR : SafetyEventSeverity.MODERATE);
        if (dto.getLatitudeStr() != null && dto.getLongitudeStr() != null) {
            event.setLocation(PositionUtils.createPositionJson(dto.getLatitudeStr(), dto.getLongitudeStr()));
        }
        event.setReportedBy(dto.getRecordedBy());
        event.setReportedAt(DateUtils.nowUtc());
        event.setStatus(SafetyEventStatus.REPORTED);
        safetyEventMapper.insert(event);
    }
}
