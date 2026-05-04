package com.zq.nautical.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum MaintenanceStatus {

    OPEN("OPEN", "待处理"),
    IN_PROGRESS("IN_PROGRESS", "进行中"),
    COMPLETED("COMPLETED", "已完成");

    @EnumValue
    private final String code;
    private final String name;

    MaintenanceStatus(String code, String name) {
        this.code = code;
        this.name = name;
    }
}
