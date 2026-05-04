package com.zq.nautical.dto;

import com.zq.nautical.entity.enums.LogEntryType;
import com.zq.nautical.entity.enums.Visibility;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class LogEntryDTO {

    @NotNull(message = "航次ID不能为空")
    private Long voyageId;

    @NotNull(message = "船舶ID不能为空")
    private Long vesselId;

    @NotNull(message = "记录日期不能为空")
    private LocalDate entryDate;

    @NotNull(message = "记录时间不能为空")
    private LocalTime entryTime;

    @NotNull(message = "日志类型不能为空")
    private LogEntryType entryType;

    private String latitudeStr;

    private String longitudeStr;

    private BigDecimal course;

    private BigDecimal speed;

    private BigDecimal heading;

    private String windDirection;

    private Integer windForce;

    private Integer seaState;

    private Visibility visibility;

    private BigDecimal barometricPressure;

    private BigDecimal temperature;

    private BigDecimal seaWaterTemperature;

    private String weatherDescription;

    private Integer engineRpm;

    private BigDecimal fuelConsumption;

    private String cargoStatus;

    private String safetyNotes;

    private Object abnormalEvents;

    private String recordedBy;
}
