package com.zq.nautical.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zq.nautical.entity.enums.CallType;
import com.zq.nautical.entity.enums.PortCallStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("port_call")
public class PortCall {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long voyageId;

    private String portName;

    private String portCode;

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
