package com.zq.nautical.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.zq.nautical.entity.enums.SafetyEventSeverity;
import com.zq.nautical.entity.enums.SafetyEventStatus;
import com.zq.nautical.entity.enums.SafetyEventType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName(value = "safety_event", autoResultMap = true)
public class SafetyEvent {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long vesselId;

    private Long voyageId;

    private SafetyEventType eventType;

    private String description;

    private SafetyEventSeverity severity;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private Object location;

    private String actions;

    private String reportedBy;

    private LocalDateTime reportedAt;

    private SafetyEventStatus status;
}
