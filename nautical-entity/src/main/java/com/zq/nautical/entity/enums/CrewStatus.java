package com.zq.nautical.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum CrewStatus {

    ON_BOARD("ON_BOARD", "在船"),
    ON_LEAVE("ON_LEAVE", "休假"),
    TRANSFERRED("TRANSFERRED", "已调动");

    @EnumValue
    private final String code;
    private final String name;

    CrewStatus(String code, String name) {
        this.code = code;
        this.name = name;
    }
}
