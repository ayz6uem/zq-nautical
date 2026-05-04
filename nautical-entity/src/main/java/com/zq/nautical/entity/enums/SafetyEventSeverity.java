package com.zq.nautical.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum SafetyEventSeverity {

    MINOR("MINOR", "轻微", 1),
    MODERATE("MODERATE", "中等", 2),
    MAJOR("MAJOR", "严重", 3),
    CATASTROPHIC("CATASTROPHIC", "灾难性", 4);

    @EnumValue
    private final String code;
    private final String name;
    private final int level;

    SafetyEventSeverity(String code, String name, int level) {
        this.code = code;
        this.name = name;
        this.level = level;
    }

    public boolean isMajorOrHigher() {
        return this.level >= 3;
    }
}
