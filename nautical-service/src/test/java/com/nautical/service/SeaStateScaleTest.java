package com.nautical.service;

import com.nautical.common.constants.SeaStateScale;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SeaStateScaleTest {

    @Test
    void testGetDescription_Level0() {
        String desc = SeaStateScale.getDescription(0);
        assertEquals("海面如镜", desc);
    }

    @Test
    void testGetDescription_Level5() {
        String desc = SeaStateScale.getDescription(5);
        assertEquals("中浪，波浪较多，波峰开始破碎，浪花明显", desc);
    }

    @Test
    void testGetDescription_Level9() {
        String desc = SeaStateScale.getDescription(9);
        assertEquals("异常巨浪，海面完全被白沫覆盖，能见度严重受影响", desc);
    }

    @Test
    void testGetDescription_InvalidLevel() {
        assertThrows(IllegalArgumentException.class, () -> {
            SeaStateScale.getDescription(-1);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            SeaStateScale.getDescription(10);
        });
    }

    @Test
    void testGetWaveHeightRange_Level0() {
        String range = SeaStateScale.getWaveHeightRange(0);
        assertEquals("0 米", range);
    }

    @Test
    void testGetWaveHeightRange_Level5() {
        String range = SeaStateScale.getWaveHeightRange(5);
        assertEquals("2.0-4.0 米", range);
    }

    @Test
    void testGetWaveHeightRange_Level9() {
        String range = SeaStateScale.getWaveHeightRange(9);
        assertEquals("> 14.0 米", range);
    }

    @Test
    void testFromWaveHeight() {
        assertEquals(0, SeaStateScale.fromWaveHeight(0.0));
        assertEquals(2, SeaStateScale.fromWaveHeight(0.5));
        assertEquals(4, SeaStateScale.fromWaveHeight(1.5));
        assertEquals(6, SeaStateScale.fromWaveHeight(5.0));
        assertEquals(8, SeaStateScale.fromWaveHeight(10.0));
        assertEquals(9, SeaStateScale.fromWaveHeight(15.0));
    }

    @Test
    void testIsRough_Level4() {
        assertFalse(SeaStateScale.isRough(4));
    }

    @Test
    void testIsRough_Level5() {
        assertTrue(SeaStateScale.isRough(5));
    }

    @Test
    void testIsRough_Level9() {
        assertTrue(SeaStateScale.isRough(9));
    }

    @Test
    void testGetWindForceEquivalent() {
        assertEquals(0, SeaStateScale.getWindForceEquivalent(0));
        assertEquals(4, SeaStateScale.getWindForceEquivalent(3));
        assertEquals(8, SeaStateScale.getWindForceEquivalent(6));
        assertEquals(12, SeaStateScale.getWindForceEquivalent(9));
    }
}
