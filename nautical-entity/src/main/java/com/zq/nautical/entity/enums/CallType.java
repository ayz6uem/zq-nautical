package com.zq.nautical.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum CallType {

    LOADING("LOADING", "装货"),
    DISCHARGING("DISCHARGING", "卸货"),
    BUNKERING("BUNKERING", "加油"),
    REPAIR("REPAIR", "维修"),
    CREW_CHANGE("CREW_CHANGE", "船员换班");

    @EnumValue
    private final String code;
    private final String name;

    CallType(String code, String name) {
        this.code = code;
        this.name = name;
    }
}
