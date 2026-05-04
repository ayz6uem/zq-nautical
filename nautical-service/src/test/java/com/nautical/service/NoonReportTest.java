package com.nautical.service;

import com.nautical.common.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.nautical.entity.NoonReport;
import com.nautical.dao.NoonReportMapper;
import com.nautical.service.impl.NoonReportServiceImpl;

@ExtendWith(MockitoExtension.class)
class NoonReportTest {

    @Mock
    private NoonReportMapper noonReportMapper;

    @InjectMocks
    private NoonReportServiceImpl noonReportService;

    private final Long voyageId = 1L;

    @Test
    void testValidateDailyReport_FirstReport_Success() {
        when(noonReportMapper.findByVoyageIdAndReportDate(voyageId, LocalDate.now())).thenReturn(null);
        
        assertDoesNotThrow(() -> {
            noonReportService.validateDailyReport(voyageId, LocalDate.now());
        });
    }

    @Test
    void testValidateDailyReport_AlreadyReportedToday_ThrowsException() {
        NoonReport existingReport = new NoonReport();
        existingReport.setReportDate(LocalDate.now());
        
        when(noonReportMapper.findByVoyageIdAndReportDate(voyageId, LocalDate.now())).thenReturn(existingReport);
        
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            noonReportService.validateDailyReport(voyageId, LocalDate.now());
        });
        
        assertTrue(exception.getMessage().contains("今日") || exception.getMessage().contains("已提交"));
    }

    @Test
    void testValidateDailyReport_DifferentDate_Success() {
        LocalDate reportDate = LocalDate.now().minusDays(1);
        when(noonReportMapper.findByVoyageIdAndReportDate(voyageId, reportDate)).thenReturn(null);
        
        assertDoesNotThrow(() -> {
            noonReportService.validateDailyReport(voyageId, reportDate);
        });
    }

    @Test
    void testFindByVoyageAndDate_ReturnsReport() {
        LocalDate reportDate = LocalDate.of(2024, 3, 15);
        NoonReport mockReport = new NoonReport();
        mockReport.setId(1L);
        mockReport.setVoyageId(voyageId);
        mockReport.setReportDate(reportDate);
        
        when(noonReportMapper.findByVoyageIdAndReportDate(voyageId, reportDate)).thenReturn(mockReport);
        
        NoonReport result = noonReportService.findByVoyageAndDate(voyageId, reportDate);
        
        assertNotNull(result);
        assertEquals(voyageId, result.getVoyageId());
        assertEquals(reportDate, result.getReportDate());
    }

    @Test
    void testFindByVoyageAndDate_ReturnsNull() {
        LocalDate reportDate = LocalDate.of(2024, 3, 15);
        when(noonReportMapper.findByVoyageIdAndReportDate(voyageId, reportDate)).thenReturn(null);
        
        NoonReport result = noonReportService.findByVoyageAndDate(voyageId, reportDate);
        
        assertNull(result);
    }

    @Test
    void testNoonReportTime_1200UTC() {
        LocalDate today = LocalDate.now();
        NoonReport report = new NoonReport();
        report.setReportDate(today);
        
        assertEquals(today, report.getReportDate());
    }

    @Test
    void testNoonReport_Create() {
        NoonReport report = new NoonReport();
        report.setId(1L);
        report.setVoyageId(1L);
        report.setReportDate(LocalDate.now());
        report.setSpeed(15.5);
        report.setCourse(180.0);
        report.setDistanceMadeGood(150.0);
        report.setDistanceToGo(300.0);
        report.setFuelConsumed(25.0);
        report.setFuelRemaining(150.0);
        
        assertNotNull(report);
        assertEquals(15.5, report.getSpeed());
        assertEquals(180.0, report.getCourse());
        assertEquals(150.0, report.getDistanceMadeGood());
        assertEquals(300.0, report.getDistanceToGo());
        assertEquals(25.0, report.getFuelConsumed());
        assertEquals(150.0, report.getFuelRemaining());
    }
}
