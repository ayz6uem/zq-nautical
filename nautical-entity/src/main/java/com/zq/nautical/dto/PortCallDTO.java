package com.zq.nautical.dto;

import com.zq.nautical.entity.enums.CallType;
import com.zq.nautical.entity.enums.PortCallStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PortCallDTO {

    @NotNull(message = "航次ID不能为空")
    private Long voyageId;

    @NotBlank(message = "港口名称不能为空")
    private String portName;

    private String portCode;

    @NotNull(message = "停靠类型不能为空")
    private CallType callType;

    private LocalDateTime arrivalTime;

    private LocalDateTime departureTime;

    private BigDecimal cargoLoaded;

    private BigDecimal cargoDischarged;

    private BigDecimal bunkerQuantity;

    private BigDecimal portExpenses;

    private String agentName;

    private PortCallStatus status;
}
