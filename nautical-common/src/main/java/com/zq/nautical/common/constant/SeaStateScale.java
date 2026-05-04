package com.zq.nautical.common.constant;

import lombok.Getter;

@Getter
public enum SeaStateScale {

    STATE_0(0, "Calm (glassy)", "海况0级", "0 m"),
    STATE_1(1, "Calm (rippled)", "海况1级", "0-0.1 m"),
    STATE_2(2, "Smooth", "海况2级", "0.1-0.5 m"),
    STATE_3(3, "Slight", "海况3级", "0.5-1.25 m"),
    STATE_4(4, "Moderate", "海况4级", "1.25-2.5 m"),
    STATE_5(5, "Rough", "海况5级", "2.5-4 m"),
    STATE_6(6, "Very rough", "海况6级", "4-6 m"),
    STATE_7(7, "High", "海况7级", "6-9 m"),
    STATE_8(8, "Very high", "海况8级", "9-14 m"),
    STATE_9(9, "Phenomenal", "海况9级", ">14 m");

    private final int state;
    private final String description;
    private final String descriptionCn;
    private final String waveHeight;

    SeaStateScale(int state, String description, String descriptionCn, String waveHeight) {
        this.state = state;
        this.description = description;
        this.descriptionCn = descriptionCn;
        this.waveHeight = waveHeight;
    }

    public static SeaStateScale fromState(int state) {
        for (SeaStateScale scale : values()) {
            if (scale.state == state) {
                return scale;
            }
        }
        throw new IllegalArgumentException("Invalid sea state: " + state);
    }
}
