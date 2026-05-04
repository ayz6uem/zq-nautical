package com.zq.nautical.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class NoonReportDTO {

    @NotNull(message = "航次ID不能为空")
    private Long voyageId;

    @NotNull(message = "报告日期不能为空")
    private LocalDate reportDate;

    private String latitudeStr;

    private String longitudeStr;

    private BigDecimal course;

    private BigDecimal speed;

    private BigDecimal distanceMadeGood;

    private BigDecimal distanceToGo;

    private BigDecimal fuelConsumed;

    private BigDecimal fuelRemaining;

    private String cargoStatus;

    private String weatherSummary;

    private LocalDateTime eta;

    private String remarks;
}
