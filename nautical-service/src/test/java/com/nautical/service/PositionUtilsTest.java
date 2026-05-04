package com.nautical.service;

import com.nautical.common.utils.PositionUtils;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PositionUtilsTest {

    @Test
    void testParseLatitude_North() {
        double lat = PositionUtils.parseLatitude("N 31°14.5'");
        assertEquals(31.2417, lat, 0.001);
    }

    @Test
    void testParseLatitude_South() {
        double lat = PositionUtils.parseLatitude("S 31°14.5'");
        assertEquals(-31.2417, lat, 0.001);
    }

    @Test
    void testParseLongitude_East() {
        double lon = PositionUtils.parseLongitude("E 121°28.8'");
        assertEquals(121.48, lon, 0.001);
    }

    @Test
    void testParseLongitude_West() {
        double lon = PositionUtils.parseLongitude("W 121°28.8'");
        assertEquals(-121.48, lon, 0.001);
    }

    @Test
    void testFormatLatitude_North() {
        String result = PositionUtils.formatLatitude(31.2417);
        assertTrue(result.startsWith("N "));
        assertTrue(result.contains("31°"));
    }

    @Test
    void testFormatLatitude_South() {
        String result = PositionUtils.formatLatitude(-31.2417);
        assertTrue(result.startsWith("S "));
    }

    @Test
    void testFormatLongitude_East() {
        String result = PositionUtils.formatLongitude(121.48);
        assertTrue(result.startsWith("E "));
        assertTrue(result.contains("121°"));
    }

    @Test
    void testFormatLongitude_West() {
        String result = PositionUtils.formatLongitude(-121.48);
        assertTrue(result.startsWith("W "));
    }

    @Test
    void testIsValidLatitude_Valid() {
        assertTrue(PositionUtils.isValidLatitude("N 31°14.5'"));
        assertTrue(PositionUtils.isValidLatitude("S 90°0.0'"));
        assertTrue(PositionUtils.isValidLatitude("N 0°0.0'"));
    }

    @Test
    void testIsValidLatitude_Invalid() {
        assertFalse(PositionUtils.isValidLatitude("N 91°0.0'"));
        assertFalse(PositionUtils.isValidLatitude("X 31°14.5'"));
        assertFalse(PositionUtils.isValidLatitude("invalid"));
    }

    @Test
    void testIsValidLongitude_Valid() {
        assertTrue(PositionUtils.isValidLongitude("E 121°28.8'"));
        assertTrue(PositionUtils.isValidLongitude("W 180°0.0'"));
        assertTrue(PositionUtils.isValidLongitude("E 0°0.0'"));
    }

    @Test
    void testIsValidLongitude_Invalid() {
        assertFalse(PositionUtils.isValidLongitude("E 181°0.0'"));
        assertFalse(PositionUtils.isValidLongitude("X 121°28.8'"));
        assertFalse(PositionUtils.isValidLongitude("invalid"));
    }

    @Test
    void testParseLatitude_InvalidFormat_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            PositionUtils.parseLatitude("invalid");
        });
    }

    @Test
    void testParseLongitude_InvalidFormat_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            PositionUtils.parseLongitude("invalid");
        });
    }
}
