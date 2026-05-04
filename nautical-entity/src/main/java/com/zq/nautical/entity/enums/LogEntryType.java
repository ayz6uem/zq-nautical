package com.zq.nautical.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum LogEntryType {

    NAVIGATION("NAVIGATION", "航行记录"),
    WEATHER("WEATHER", "气象记录"),
    CARGO("CARGO", "货物记录"),
    SAFETY("SAFETY", "安全记录"),
    MAINTENANCE("MAINTENANCE", "维护记录"),
    PORT("PORT", "港口记录"),
    OTHER("OTHER", "其他");

    @EnumValue
    private final String code;
    private final String name;

    LogEntryType(String code, String name) {
        this.code = code;
        this.name = name;
    }
}
