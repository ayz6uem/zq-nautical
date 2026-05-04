package com.zq.nautical.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum SafetyEventStatus {

    REPORTED("REPORTED", "已报告"),
    INVESTIGATED("INVESTIGATED", "已调查"),
    CLOSED("CLOSED", "已关闭");

    @EnumValue
    private final String code;
    private final String name;

    SafetyEventStatus(String code, String name) {
        this.code = code;
        this.name = name;
    }
}
