package com.zq.nautical.dto;

import com.zq.nautical.entity.enums.SafetyEventSeverity;
import com.zq.nautical.entity.enums.SafetyEventStatus;
import com.zq.nautical.entity.enums.SafetyEventType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SafetyEventDTO {

    private Long vesselId;

    private Long voyageId;

    @NotNull(message = "事件类型不能为空")
    private SafetyEventType eventType;

    @NotBlank(message = "事件描述不能为空")
    private String description;

    @NotNull(message = "严重程度不能为空")
    private SafetyEventSeverity severity;

    private String latitudeStr;

    private String longitudeStr;

    private String actions;

    private String reportedBy;

    private LocalDateTime reportedAt;

    private SafetyEventStatus status;
}
