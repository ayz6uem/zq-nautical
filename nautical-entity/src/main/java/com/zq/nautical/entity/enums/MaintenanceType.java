package com.zq.nautical.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum MaintenanceType {

    PLANNED("PLANNED", "计划维护"),
    UNPLANNED("UNPLANNED", "非计划维护"),
    EMERGENCY("EMERGENCY", "紧急维护");

    @EnumValue
    private final String code;
    private final String name;

    MaintenanceType(String code, String name) {
        this.code = code;
        this.name = name;
    }
}
