package com.zq.nautical.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.zq.nautical.entity.enums.LogEntryType;
import com.zq.nautical.entity.enums.Visibility;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@TableName(value = "log_entry", autoResultMap = true)
public class LogEntry {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long voyageId;

    private Long vesselId;

    private LocalDate entryDate;

    private LocalTime entryTime;

    private LogEntryType entryType;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private Object position;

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

    @TableField(typeHandler = JacksonTypeHandler.class)
    private Object abnormalEvents;

    private String recordedBy;

    private LocalDateTime createdAt;
}
