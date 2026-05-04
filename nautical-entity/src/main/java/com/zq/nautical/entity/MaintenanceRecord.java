package com.zq.nautical.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.zq.nautical.entity.enums.MaintenanceStatus;
import com.zq.nautical.entity.enums.MaintenanceType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName(value = "maintenance_record", autoResultMap = true)
public class MaintenanceRecord {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long vesselId;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private Object equipment;

    private MaintenanceType maintenanceType;

    private String description;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private Object partsUsed;

    private String performedBy;

    private LocalDateTime startedAt;

    private LocalDateTime completedAt;

    private MaintenanceStatus status;
}
