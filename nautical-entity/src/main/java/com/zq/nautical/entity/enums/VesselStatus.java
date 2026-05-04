package com.zq.nautical.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum VesselStatus {

    ACTIVE("ACTIVE", "活跃"),
    IN_SERVICE("IN_SERVICE", "在役"),
    DRY_DOCK("DRY_DOCK", "干坞"),
    DECOMMISSIONED("DECOMMISSIONED", "退役");

    @EnumValue
    private final String code;
    private final String name;

    VesselStatus(String code, String name) {
        this.code = code;
        this.name = name;
    }
}
