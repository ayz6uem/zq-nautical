package com.zq.nautical.common.constant;

import java.time.Duration;

public final class NauticalConstants {

    public static final Duration LOG_ENTRY_MIN_INTERVAL = Duration.ofHours(4);
    public static final Duration NOON_REPORT_INTERVAL = Duration.ofHours(24);
    public static final int CERTIFICATE_EXPIRY_WARNING_DAYS = 90;
    public static final int SAFETY_EVENT_MAJOR_REPORT_HOURS = 2;
    public static final int HEAVY_WEATHER_WIND_FORCE_THRESHOLD = 8;

    public static final String POSITION_LATITUDE_PATTERN = "^([NS])(\\d{2})°(\\d{2}\\.\\d)'$";
    public static final String POSITION_LONGITUDE_PATTERN = "^([EW])(\\d{3})°(\\d{2}\\.\\d)'$";

    public static final String TIME_ZONE_UTC = "UTC";

    private NauticalConstants() {
    }
}
