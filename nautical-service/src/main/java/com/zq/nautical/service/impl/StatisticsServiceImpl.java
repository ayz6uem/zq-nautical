package com.zq.nautical.service.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zq.nautical.dto.StatisticsDTO;
import com.zq.nautical.entity.*;
import com.zq.nautical.entity.enums.VoyageStatus;
import com.zq.nautical.mapper.*;
import com.zq.nautical.service.StatisticsService;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final VesselMapper vesselMapper;
    private final VoyageMapper voyageMapper;
    private final LogEntryMapper logEntryMapper;
    private final SafetyEventMapper safetyEventMapper;
    private final PortCallMapper portCallMapper;
    private final NoonReportMapper noonReportMapper;

    @Override
    @Cacheable(value = "statistics", key = "'overall'")
    public StatisticsDTO getOverallStatistics() {
        StatisticsDTO dto = new StatisticsDTO();
        
        dto.setTotalVessels(vesselMapper.selectCount(null));
        dto.setTotalVoyages(voyageMapper.selectCount(null));
        dto.setActiveVoyages(voyageMapper.selectCount(
            new LambdaQueryWrapper<Voyage>().eq(Voyage::getStatus, VoyageStatus.IN_PROGRESS)
        ));
        dto.setTotalLogEntries(logEntryMapper.selectCount(null));
        dto.setTotalSafetyEvents(safetyEventMapper.selectCount(null));
        dto.setTotalPortCalls(portCallMapper.selectCount(null));
        
        List<Voyage> allVoyages = voyageMapper.selectList(null);
        BigDecimal totalDistance = allVoyages.stream()
            .map(v -> v.getDistance() != null ? v.getDistance() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        dto.setTotalDistance(totalDistance);
        
        List<NoonReport> allNoonReports = noonReportMapper.selectList(null);
        BigDecimal totalFuel = allNoonReports.stream()
            .map(n -> n.getFuelConsumed() != null ? n.getFuelConsumed() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        dto.setTotalFuelConsumption(totalFuel);
        
        List<LogEntry> entriesWithSpeed = logEntryMapper.selectList(
            new LambdaQueryWrapper<LogEntry>().isNotNull(LogEntry::getSpeed)
        );
        if (!entriesWithSpeed.isEmpty()) {
            double avgSpeed = entriesWithSpeed.stream()
                .mapToDouble(e -> e.getSpeed() != null ? e.getSpeed().doubleValue() : 0.0)
                .average()
                .orElse(0.0);
            dto.setAverageSpeed(Math.round(avgSpeed * 100.0) / 100.0);
        } else {
            dto.setAverageSpeed(0.0);
        }
        
        dto.setVesselTypeDistribution(getVesselTypeDistribution());
        dto.setSafetyEventDistribution(getSafetyEventDistribution());
        dto.setPortCallFrequency(getPortCallFrequency());
        dto.setMonthlyStatistics(Collections.emptyList());
        
        return dto;
    }

    @Override
    public byte[] exportVoyageReport(Long voyageId) {
        Voyage voyage = voyageMapper.selectById(voyageId);
        if (voyage == null) {
            throw new IllegalArgumentException("航次不存在");
        }
        
        List<LogEntry> logEntries = logEntryMapper.findByVoyageId(voyageId);
        List<PortCall> portCalls = portCallMapper.findByVoyageId(voyageId);
        List<NoonReport> noonReports = noonReportMapper.findByVoyageId(voyageId);
        
        List<VoyageReportRow> rows = new ArrayList<>();
        
        VoyageReportRow headerRow = new VoyageReportRow();
        headerRow.setType("航次信息");
        headerRow.setDate(voyage.getDepartureTime() != null ? voyage.getDepartureTime().toLocalDate().toString() : "");
        headerRow.setTime(voyage.getDepartureTime() != null ? voyage.getDepartureTime().toLocalTime().toString() : "");
        headerRow.setDescription(String.format("航次号: %s, 出发港: %s, 目的港: %s", 
            voyage.getVoyageNo(), voyage.getDeparturePort(), voyage.getArrivalPort()));
        rows.add(headerRow);
        
        for (LogEntry entry : logEntries) {
            VoyageReportRow row = new VoyageReportRow();
            row.setType("日志记录 - " + (entry.getEntryType() != null ? entry.getEntryType().getName() : ""));
            row.setDate(entry.getEntryDate() != null ? entry.getEntryDate().toString() : "");
            row.setTime(entry.getEntryTime() != null ? entry.getEntryTime().toString() : "");
            row.setDescription(String.format("航向: %s, 航速: %s, 风力: %d级", 
                entry.getCourse(), entry.getSpeed(), entry.getWindForce() != null ? entry.getWindForce() : 0));
            rows.add(row);
        }
        
        for (PortCall portCall : portCalls) {
            VoyageReportRow row = new VoyageReportRow();
            row.setType("港口停靠 - " + (portCall.getCallType() != null ? portCall.getCallType().getName() : ""));
            row.setDate(portCall.getArrivalTime() != null ? portCall.getArrivalTime().toLocalDate().toString() : "");
            row.setTime(portCall.getArrivalTime() != null ? portCall.getArrivalTime().toLocalTime().toString() : "");
            row.setDescription(String.format("港口: %s, 装货: %s, 卸货: %s", 
                portCall.getPortName(), portCall.getCargoLoaded(), portCall.getCargoDischarged()));
            rows.add(row);
        }
        
        for (NoonReport report : noonReports) {
            VoyageReportRow row = new VoyageReportRow();
            row.setType("中午报");
            row.setDate(report.getReportDate() != null ? report.getReportDate().toString() : "");
            row.setTime("12:00");
            row.setDescription(String.format("实际航程: %s, 剩余航程: %s, 燃油消耗: %s", 
                report.getDistanceMadeGood(), report.getDistanceToGo(), report.getFuelConsumed()));
            rows.add(row);
        }
        
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            EasyExcel.write(outputStream, VoyageReportRow.class)
                .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                .sheet("航次报告")
                .doWrite(rows);
            return outputStream.toByteArray();
        } catch (IOException e) {
            log.error("Failed to export voyage report", e);
            throw new RuntimeException("导出航次报告失败", e);
        }
    }

    private Map<String, Long> getVesselTypeDistribution() {
        Map<String, Long> distribution = new LinkedHashMap<>();
        List<Vessel> vessels = vesselMapper.selectList(null);
        for (Vessel vessel : vessels) {
            if (vessel.getVesselType() != null) {
                String key = vessel.getVesselType().getName();
                distribution.put(key, distribution.getOrDefault(key, 0L) + 1);
            }
        }
        return distribution;
    }

    private Map<String, Long> getSafetyEventDistribution() {
        Map<String, Long> distribution = new LinkedHashMap<>();
        List<SafetyEvent> events = safetyEventMapper.selectList(null);
        for (SafetyEvent event : events) {
            if (event.getEventType() != null) {
                String key = event.getEventType().getName();
                distribution.put(key, distribution.getOrDefault(key, 0L) + 1);
            }
        }
        return distribution;
    }

    private Map<String, Long> getPortCallFrequency() {
        Map<String, Long> frequency = new LinkedHashMap<>();
        List<java.util.Map<String, Object>> results = portCallMapper.findPortCallFrequency();
        for (java.util.Map<String, Object> result : results) {
            String portName = (String) result.get("port_name");
            Long count = ((Number) result.get("count")).longValue();
            frequency.put(portName, count);
        }
        return frequency;
    }

    @Data
    @AllArgsConstructor
    public static class VoyageReportRow {
        @ExcelProperty("类型")
        private String type;
        
        @ExcelProperty("日期")
        private String date;
        
        @ExcelProperty("时间")
        private String time;
        
        @ExcelProperty("描述")
        private String description;

        public VoyageReportRow() {
        }
    }
}
