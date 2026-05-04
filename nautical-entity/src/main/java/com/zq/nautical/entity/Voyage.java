package com.zq.nautical.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zq.nautical.entity.enums.VoyageStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("voyage")
public class Voyage {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long vesselId;

    private String voyageNo;

    private String departurePort;

    private String arrivalPort;

    private LocalDateTime departureTime;

    private LocalDateTime estimatedArrival;

    private LocalDateTime actualArrival;

    private BigDecimal distance;

    private String cargoType;

    private BigDecimal cargoWeight;

    private VoyageStatus status;

    private Long captainId;
}
