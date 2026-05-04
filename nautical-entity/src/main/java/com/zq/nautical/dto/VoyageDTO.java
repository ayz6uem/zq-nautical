package com.zq.nautical.dto;

import com.zq.nautical.entity.enums.VoyageStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class VoyageDTO {

    @NotNull(message = "船舶ID不能为空")
    private Long vesselId;

    @NotBlank(message = "航次号不能为空")
    private String voyageNo;

    @NotBlank(message = "出发港不能为空")
    private String departurePort;

    @NotBlank(message = "目的港不能为空")
    private String arrivalPort;

    private LocalDateTime departureTime;

    private LocalDateTime estimatedArrival;

    private BigDecimal distance;

    private String cargoType;

    private BigDecimal cargoWeight;

    private VoyageStatus status;

    private Long captainId;
}
