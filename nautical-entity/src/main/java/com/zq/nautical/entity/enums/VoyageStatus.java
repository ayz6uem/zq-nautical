package com.zq.nautical.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum VoyageStatus {

    PLANNED("PLANNED", "计划中"),
    IN_PROGRESS("IN_PROGRESS", "进行中"),
    COMPLETED("COMPLETED", "已完成"),
    CANCELLED("CANCELLED", "已取消");

    @EnumValue
    private final String code;
    private final String name;

    VoyageStatus(String code, String name) {
        this.code = code;
        this.name = name;
    }
}
