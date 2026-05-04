package com.zq.nautical.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName(value = "noon_report", autoResultMap = true)
public class NoonReport {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long voyageId;

    private LocalDate reportDate;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private Object position;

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
