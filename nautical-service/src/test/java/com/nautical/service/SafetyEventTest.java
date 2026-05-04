package com.nautical.service;

import com.nautical.common.constants.NauticalConstants;
import com.nautical.common.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.nautical.entity.SafetyEvent;
import com.nautical.dao.SafetyEventMapper;
import com.nautical.service.impl.SafetyEventServiceImpl;
import com.nautical.entity.enums.SafetyEventSeverity;

@ExtendWith(MockitoExtension.class)
class SafetyEventTest {

    @Mock
    private SafetyEventMapper safetyEventMapper;

    @InjectMocks
    private SafetyEventServiceImpl safetyEventService;

    private final Long eventId = 1L;

    @Test
    void testValidateReportTiming_MinorEvent_AlwaysAllowed() {
        SafetyEvent event = new SafetyEvent();
        event.setSeverity(SafetyEventSeverity.MINOR.name());
        event.setCreatedAt(LocalDateTime.now().minusHours(10));
        
        when(safetyEventMapper.selectById(eventId)).thenReturn(event);
        
        assertDoesNotThrow(() -> {
            safetyEventService.validateReportTiming(eventId, LocalDateTime.now());
        });
    }

    @Test
    void testValidateReportTiming_ModerateEvent_AlwaysAllowed() {
        SafetyEvent event = new SafetyEvent();
        event.setSeverity(SafetyEventSeverity.MODERATE.name());
        event.setCreatedAt(LocalDateTime.now().minusHours(10));
        
        when(safetyEventMapper.selectById(eventId)).thenReturn(event);
        
        assertDoesNotThrow(() -> {
            safetyEventService.validateReportTiming(eventId, LocalDateTime.now());
        });
    }

    @Test
    void testValidateReportTiming_MajorEvent_Within2Hours_Success() {
        SafetyEvent event = new SafetyEvent();
        event.setSeverity(SafetyEventSeverity.MAJOR.name());
        event.setCreatedAt(LocalDateTime.now().minusHours(1));
        
        when(safetyEventMapper.selectById(eventId)).thenReturn(event);
        
        assertDoesNotThrow(() -> {
            safetyEventService.validateReportTiming(eventId, LocalDateTime.now());
        });
    }

    @Test
    void testValidateReportTiming_MajorEvent_After2Hours_ThrowsException() {
        SafetyEvent event = new SafetyEvent();
        event.setSeverity(SafetyEventSeverity.MAJOR.name());
        event.setCreatedAt(LocalDateTime.now().minusHours(3));
        
        when(safetyEventMapper.selectById(eventId)).thenReturn(event);
        
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            safetyEventService.validateReportTiming(eventId, LocalDateTime.now());
        });
        
        assertTrue(exception.getMessage().contains("2小时") || exception.getMessage().contains("超时"));
    }

    @Test
    void testValidateReportTiming_CatastrophicEvent_Within2Hours_Success() {
        SafetyEvent event = new SafetyEvent();
        event.setSeverity(SafetyEventSeverity.CATASTROPHIC.name());
        event.setCreatedAt(LocalDateTime.now().minusHours(1));
        
        when(safetyEventMapper.selectById(eventId)).thenReturn(event);
        
        assertDoesNotThrow(() -> {
            safetyEventService.validateReportTiming(eventId, LocalDateTime.now());
        });
    }

    @Test
    void testValidateReportTiming_CatastrophicEvent_After2Hours_ThrowsException() {
        SafetyEvent event = new SafetyEvent();
        event.setSeverity(SafetyEventSeverity.CATASTROPHIC.name());
        event.setCreatedAt(LocalDateTime.now().minusHours(3));
        
        when(safetyEventMapper.selectById(eventId)).thenReturn(event);
        
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            safetyEventService.validateReportTiming(eventId, LocalDateTime.now());
        });
        
        assertTrue(exception.getMessage().contains("2小时") || exception.getMessage().contains("超时"));
    }

    @Test
    void testIsUrgentSeverity_Minor_ReturnsFalse() {
        assertFalse(safetyEventService.isUrgentSeverity(SafetyEventSeverity.MINOR));
    }

    @Test
    void testIsUrgentSeverity_Moderate_ReturnsFalse() {
        assertFalse(safetyEventService.isUrgentSeverity(SafetyEventSeverity.MODERATE));
    }

    @Test
    void testIsUrgentSeverity_Major_ReturnsTrue() {
        assertTrue(safetyEventService.isUrgentSeverity(SafetyEventSeverity.MAJOR));
    }

    @Test
    void testIsUrgentSeverity_Catastrophic_ReturnsTrue() {
        assertTrue(safetyEventService.isUrgentSeverity(SafetyEventSeverity.CATASTROPHIC));
    }

    @Test
    void testSafetyEventReportHoursConstant() {
        assertEquals(2, NauticalConstants.SAFETY_EVENT_REPORT_HOURS);
    }

    @Test
    void testSafetyEvent_Create() {
        SafetyEvent event = new SafetyEvent();
        event.setId(1L);
        event.setVesselId(1L);
        event.setVoyageId(1L);
        event.setEventType("COLLISION_RISK");
        event.setDescription("Test description");
        event.setSeverity(SafetyEventSeverity.MAJOR.name());
        event.setReportedBy("Captain Smith");
        event.setReportedAt(LocalDateTime.now());
        event.setStatus("REPORTED");
        
        assertNotNull(event);
        assertEquals("COLLISION_RISK", event.getEventType());
        assertEquals(SafetyEventSeverity.MAJOR.name(), event.getSeverity());
        assertEquals("Captain Smith", event.getReportedBy());
    }
}
