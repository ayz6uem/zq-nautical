package com.zq.nautical.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum VesselType {

    CARGO("CARGO", "货船"),
    TANKER("TANKER", "油轮"),
    CONTAINER("CONTAINER", "集装箱船"),
    PASSENGER("PASSENGER", "客船"),
    FISHING("FISHING", "渔船"),
    TUG("TUG", "拖船"),
    OTHER("OTHER", "其他");

    @EnumValue
    private final String code;
    private final String name;

    VesselType(String code, String name) {
        this.code = code;
        this.name = name;
    }
}
