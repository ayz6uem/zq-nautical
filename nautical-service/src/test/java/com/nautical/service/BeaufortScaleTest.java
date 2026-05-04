package com.nautical.service;

import com.nautical.common.constants.BeaufortScale;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BeaufortScaleTest {

    @Test
    void testGetDescription_Level0() {
        String desc = BeaufortScale.getDescription(0);
        assertEquals("无风", desc);
    }

    @Test
    void testGetDescription_Level8() {
        String desc = BeaufortScale.getDescription(8);
        assertEquals("大风", desc);
    }

    @Test
    void testGetDescription_Level12() {
        String desc = BeaufortScale.getDescription(12);
        assertEquals("飓风", desc);
    }

    @Test
    void testGetDescription_InvalidLevel() {
        assertThrows(IllegalArgumentException.class, () -> {
            BeaufortScale.getDescription(-1);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            BeaufortScale.getDescription(13);
        });
    }

    @Test
    void testGetWindSpeedRange_Level0() {
        String range = BeaufortScale.getWindSpeedRange(0);
        assertEquals("< 1 节", range);
    }

    @Test
    void testGetWindSpeedRange_Level8() {
        String range = BeaufortScale.getWindSpeedRange(8);
        assertEquals("34-40 节", range);
    }

    @Test
    void testIsHeavyWeather_Level7() {
        assertFalse(BeaufortScale.isHeavyWeather(7));
    }

    @Test
    void testIsHeavyWeather_Level8() {
        assertTrue(BeaufortScale.isHeavyWeather(8));
    }

    @Test
    void testIsHeavyWeather_Level12() {
        assertTrue(BeaufortScale.isHeavyWeather(12));
    }

    @Test
    void testGetSeaState_Level0() {
        String seaState = BeaufortScale.getSeaState(0);
        assertEquals("海面如镜", seaState);
    }

    @Test
    void testGetSeaState_Level8() {
        String seaState = BeaufortScale.getSeaState(8);
        assertEquals("浪长高有浪花", seaState);
    }

    @Test
    void testFromWindSpeed() {
        assertEquals(0, BeaufortScale.fromWindSpeed(0));
        assertEquals(4, BeaufortScale.fromWindSpeed(10));
        assertEquals(8, BeaufortScale.fromWindSpeed(35));
        assertEquals(12, BeaufortScale.fromWindSpeed(100));
    }

    @Test
    void testMinWindSpeed_Level8() {
        assertEquals(34, BeaufortScale.MIN_WIND_SPEED);
    }
}
