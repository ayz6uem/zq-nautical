package com.zq.nautical.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum Visibility {

    EXCELLENT("EXCELLENT", "极好", "10海里以上"),
    GOOD("GOOD", "良好", "5-10海里"),
    MODERATE("MODERATE", "一般", "2-5海里"),
    POOR("POOR", "差", "0.5-2海里"),
    VERY_POOR("VERY_POOR", "极差", "0.5海里以下");

    @EnumValue
    private final String code;
    private final String name;
    private final String range;

    Visibility(String code, String name, String range) {
        this.code = code;
        this.name = name;
        this.range = range;
    }
}
