package com.zq.nautical.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum PortCallStatus {

    ARRIVED("ARRIVED", "已抵达"),
    IN_PORT("IN_PORT", "在港"),
    DEPARTED("DEPARTED", "已离港");

    @EnumValue
    private final String code;
    private final String name;

    PortCallStatus(String code, String name) {
        this.code = code;
        this.name = name;
    }
}
