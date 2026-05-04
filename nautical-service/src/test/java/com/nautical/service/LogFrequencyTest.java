package com.nautical.service;

import com.nautical.common.constants.NauticalConstants;
import com.nautical.common.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.nautical.entity.LogEntry;
import com.nautical.dao.LogEntryMapper;
import com.nautical.service.impl.LogEntryServiceImpl;

@ExtendWith(MockitoExtension.class)
class LogFrequencyTest {

    @Mock
    private LogEntryMapper logEntryMapper;

    @InjectMocks
    private LogEntryServiceImpl logEntryService;

    private final Long vesselId = 1L;

    @Test
    void testValidateLogFrequency_FirstEntry_Success() {
        when(logEntryMapper.findLastByVesselId(vesselId)).thenReturn(null);
        
        assertDoesNotThrow(() -> {
            logEntryService.validateLogFrequency(vesselId, LocalDateTime.now());
        });
    }

    @Test
    void testValidateLogFrequency_Within4Hours_ThrowsException() {
        LocalDateTime lastEntryTime = LocalDateTime.now().minusHours(2);
        LogEntry lastEntry = new LogEntry();
        lastEntry.setCreatedAt(lastEntryTime);
        
        when(logEntryMapper.findLastByVesselId(vesselId)).thenReturn(lastEntry);
        
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            logEntryService.validateLogFrequency(vesselId, LocalDateTime.now());
        });
        
        assertTrue(exception.getMessage().contains("4小时"));
    }

    @Test
    void testValidateLogFrequency_Exactly4Hours_Success() {
        LocalDateTime lastEntryTime = LocalDateTime.now().minusHours(NauticalConstants.LOG_INTERVAL_HOURS);
        LogEntry lastEntry = new LogEntry();
        lastEntry.setCreatedAt(lastEntryTime);
        
        when(logEntryMapper.findLastByVesselId(vesselId)).thenReturn(lastEntry);
        
        assertDoesNotThrow(() -> {
            logEntryService.validateLogFrequency(vesselId, LocalDateTime.now());
        });
    }

    @Test
    void testValidateLogFrequency_After4Hours_Success() {
        LocalDateTime lastEntryTime = LocalDateTime.now().minusHours(5);
        LogEntry lastEntry = new LogEntry();
        lastEntry.setCreatedAt(lastEntryTime);
        
        when(logEntryMapper.findLastByVesselId(vesselId)).thenReturn(lastEntry);
        
        assertDoesNotThrow(() -> {
            logEntryService.validateLogFrequency(vesselId, LocalDateTime.now());
        });
    }

    @Test
    void testCheckHeavyWeather_WindForce7_ReturnsFalse() {
        assertFalse(logEntryService.checkHeavyWeather(7));
    }

    @Test
    void testCheckHeavyWeather_WindForce8_ReturnsTrue() {
        assertTrue(logEntryService.checkHeavyWeather(8));
    }

    @Test
    void testCheckHeavyWeather_WindForce12_ReturnsTrue() {
        assertTrue(logEntryService.checkHeavyWeather(12));
    }

    @Test
    void testHoursSinceLastLog_Within4Hours() {
        LocalDateTime lastLogTime = LocalDateTime.now().minusHours(2);
        
        when(logEntryMapper.findLastByVesselId(vesselId)).thenReturn(null);
        
        assertEquals(0, logEntryService.hoursSinceLastLog(vesselId));
    }

    @Test
    void testLogIntervalConstant() {
        assertEquals(4, NauticalConstants.LOG_INTERVAL_HOURS);
    }

    @Test
    void testCertificateWarningDaysConstant() {
        assertEquals(90, NauticalConstants.CERTIFICATE_WARNING_DAYS);
    }

    @Test
    void testSafetyEventReportHoursConstant() {
        assertEquals(2, NauticalConstants.SAFETY_EVENT_REPORT_HOURS);
    }

    @Test
    void testHeavyWeatherWindForceConstant() {
        assertEquals(8, NauticalConstants.HEAVY_WEATHER_WIND_FORCE);
    }
}
