package com.zq.nautical.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class StatisticsDTO {

    private Long totalVessels;

    private Long totalVoyages;

    private Long activeVoyages;

    private BigDecimal totalDistance;

    private BigDecimal totalFuelConsumption;

    private Double averageSpeed;

    private Long totalLogEntries;

    private Long totalSafetyEvents;

    private Long totalPortCalls;

    private Map<String, Long> vesselTypeDistribution;

    private Map<String, Long> safetyEventDistribution;

    private Map<String, Long> portCallFrequency;

    private List<MonthlyStatistics> monthlyStatistics;

    @Data
    public static class MonthlyStatistics {
        private String month;
        private Long voyageCount;
        private BigDecimal distance;
        private BigDecimal fuelConsumption;
    }
}
