package com.nautical.service;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.nautical.common.utils.PositionUtils;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GeoJsonTest {

    @Test
    void testCreateGeoJsonLineString_EmptyList() {
        List<JSONObject> positions = new ArrayList<>();
        String geoJson = PositionUtils.createGeoJsonLineString(positions);
        
        assertNotNull(geoJson);
        JSONObject json = JSON.parseObject(geoJson);
        assertEquals("LineString", json.getString("type"));
        assertNotNull(json.getJSONArray("coordinates"));
        assertEquals(0, json.getJSONArray("coordinates").size());
    }

    @Test
    void testCreateGeoJsonLineString_SinglePoint() {
        List<JSONObject> positions = new ArrayList<>();
        JSONObject pos1 = new JSONObject();
        pos1.put("longitude", 121.47);
        pos1.put("latitude", 31.23);
        positions.add(pos1);
        
        String geoJson = PositionUtils.createGeoJsonLineString(positions);
        
        assertNotNull(geoJson);
        JSONObject json = JSON.parseObject(geoJson);
        assertEquals("LineString", json.getString("type"));
        JSONArray coords = json.getJSONArray("coordinates");
        assertEquals(1, coords.size());
        JSONArray point = coords.getJSONArray(0);
        assertEquals(121.47, point.getDouble(0), 0.001);
        assertEquals(31.23, point.getDouble(1), 0.001);
    }

    @Test
    void testCreateGeoJsonLineString_MultiplePoints() {
        List<JSONObject> positions = new ArrayList<>();
        
        JSONObject pos1 = new JSONObject();
        pos1.put("longitude", 121.47);
        pos1.put("latitude", 31.23);
        positions.add(pos1);
        
        JSONObject pos2 = new JSONObject();
        pos2.put("longitude", 121.50);
        pos2.put("latitude", 31.25);
        positions.add(pos2);
        
        JSONObject pos3 = new JSONObject();
        pos3.put("longitude", 121.55);
        pos3.put("latitude", 31.28);
        positions.add(pos3);
        
        String geoJson = PositionUtils.createGeoJsonLineString(positions);
        
        assertNotNull(geoJson);
        JSONObject json = JSON.parseObject(geoJson);
        assertEquals("LineString", json.getString("type"));
        JSONArray coords = json.getJSONArray("coordinates");
        assertEquals(3, coords.size());
        
        for (int i = 0; i < 3; i++) {
            JSONArray point = coords.getJSONArray(i);
            assertEquals(positions.get(i).getDouble("longitude"), point.getDouble(0), 0.001);
            assertEquals(positions.get(i).getDouble("latitude"), point.getDouble(1), 0.001);
        }
    }

    @Test
    void testCreateGeoJsonLineString_WithStringCoordinates() {
        List<JSONObject> positions = new ArrayList<>();
        
        JSONObject pos1 = new JSONObject();
        pos1.put("longitudeStr", "E 121°28.8'");
        pos1.put("latitudeStr", "N 31°14.5'");
        positions.add(pos1);
        
        String geoJson = PositionUtils.createGeoJsonLineString(positions);
        
        assertNotNull(geoJson);
        JSONObject json = JSON.parseObject(geoJson);
        assertEquals("LineString", json.getString("type"));
    }

    @Test
    void testGeoJsonStructure() {
        List<JSONObject> positions = new ArrayList<>();
        JSONObject pos = new JSONObject();
        pos.put("longitude", 121.47);
        pos.put("latitude", 31.23);
        positions.add(pos);
        
        String geoJson = PositionUtils.createGeoJsonLineString(positions);
        JSONObject json = JSON.parseObject(geoJson);
        
        assertNotNull(json.getString("type"));
        assertNotNull(json.getJSONArray("coordinates"));
    }

    @Test
    void testPositionJsonStructure() {
        JSONObject position = new JSONObject();
        position.put("latitude", 31.23);
        position.put("longitude", 121.47);
        position.put("latitudeStr", "N 31°14.5'");
        position.put("longitudeStr", "E 121°28.8'");
        
        assertEquals(31.23, position.getDouble("latitude"));
        assertEquals(121.47, position.getDouble("longitude"));
        assertEquals("N 31°14.5'", position.getString("latitudeStr"));
        assertEquals("E 121°28.8'", position.getString("longitudeStr"));
    }

    @Test
    void testCoordinateOrder_LongitudeFirst() {
        JSONObject pos = new JSONObject();
        pos.put("longitude", 121.47);
        pos.put("latitude", 31.23);
        
        List<JSONObject> positions = new ArrayList<>();
        positions.add(pos);
        
        String geoJson = PositionUtils.createGeoJsonLineString(positions);
        JSONObject json = JSON.parseObject(geoJson);
        JSONArray coords = json.getJSONArray("coordinates");
        JSONArray point = coords.getJSONArray(0);
        
        assertEquals(121.47, point.getDouble(0), 0.001);
        assertEquals(31.23, point.getDouble(1), 0.001);
    }

    @Test
    void testParseAndFormat_RoundTrip() {
        String originalLat = "N 31°14.5'";
        String originalLon = "E 121°28.8'";
        
        double lat = PositionUtils.parseLatitude(originalLat);
        double lon = PositionUtils.parseLongitude(originalLon);
        
        String formattedLat = PositionUtils.formatLatitude(lat);
        String formattedLon = PositionUtils.formatLongitude(lon);
        
        assertTrue(formattedLat.startsWith("N "));
        assertTrue(formattedLon.startsWith("E "));
        assertTrue(formattedLat.contains("31°"));
        assertTrue(formattedLon.contains("121°"));
    }
}
