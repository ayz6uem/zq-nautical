package com.zq.nautical.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum SafetyEventType {

    NEAR_MISS("NEAR_MISS", "未遂事件"),
    COLLISION_RISK("COLLISION_RISK", "碰撞风险"),
    GROUNDING_RISK("GROUNDING_RISK", "搁浅风险"),
    FIRE_DRILL("FIRE_DRILL", "消防演习"),
    MAN_OVERBOARD_DRILL("MAN_OVERBOARD_DRILL", "人员落水演习"),
    POLLUTION("POLLUTION", "污染事件"),
    MEDICAL_EMERGENCY("MEDICAL_EMERGENCY", "医疗急救"),
    PIRACY_ENCOUNTER("PIRACY_ENCOUNTER", "海盗遭遇"),
    HEAVY_WEATHER("HEAVY_WEATHER", "恶劣天气");

    @EnumValue
    private final String code;
    private final String name;

    SafetyEventType(String code, String name) {
        this.code = code;
        this.name = name;
    }
}
