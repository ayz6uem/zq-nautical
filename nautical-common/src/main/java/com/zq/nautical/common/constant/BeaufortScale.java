package com.zq.nautical.common.constant;

import lombok.Getter;

@Getter
public enum BeaufortScale {

    FORCE_0(0, "Calm", "无风", "0 knots", "Sea like a mirror"),
    FORCE_1(1, "Light air", "软风", "1-3 knots", "Ripples with appearance of scales"),
    FORCE_2(2, "Light breeze", "轻风", "4-6 knots", "Small wavelets, crests of glassy appearance"),
    FORCE_3(3, "Gentle breeze", "微风", "7-10 knots", "Large wavelets, crests begin to break"),
    FORCE_4(4, "Moderate breeze", "和风", "11-16 knots", "Small waves, becoming longer, fairly frequent white horses"),
    FORCE_5(5, "Fresh breeze", "清劲风", "17-21 knots", "Moderate waves, taking more pronounced long form, many white horses"),
    FORCE_6(6, "Strong breeze", "强风", "22-27 knots", "Large waves begin to form, extensive white crests"),
    FORCE_7(7, "Moderate gale", "疾风", "28-33 knots", "Sea heaps up, white foam from breaking waves begins to be blown in streaks"),
    FORCE_8(8, "Gale", "大风", "34-40 knots", "Moderately high waves of greater length, edges of crests begin to break into spindrift"),
    FORCE_9(9, "Strong gale", "烈风", "41-47 knots", "High waves, sea begins to roll, dense streaks of foam"),
    FORCE_10(10, "Storm", "狂风", "48-55 knots", "Very high waves with long overhanging crests, sea surface white"),
    FORCE_11(11, "Violent storm", "暴风", "56-63 knots", "Exceptionally high waves, small and medium-sized ships might be for a long time lost to view"),
    FORCE_12(12, "Hurricane", "飓风", "64+ knots", "The air is filled with foam and spray, sea completely white with driving spray");

    private final int force;
    private final String name;
    private final String nameCn;
    private final String windSpeed;
    private final String seaCondition;

    BeaufortScale(int force, String name, String nameCn, String windSpeed, String seaCondition) {
        this.force = force;
        this.name = name;
        this.nameCn = nameCn;
        this.windSpeed = windSpeed;
        this.seaCondition = seaCondition;
    }

    public static BeaufortScale fromForce(int force) {
        for (BeaufortScale scale : values()) {
            if (scale.force == force) {
                return scale;
            }
        }
        throw new IllegalArgumentException("Invalid Beaufort force: " + force);
    }
}
