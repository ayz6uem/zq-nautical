package com.zq.nautical.common.util;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.zq.nautical.common.constant.NauticalConstants;
import com.zq.nautical.common.exception.BusinessException;
import com.zq.nautical.common.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
public final class PositionUtils {

    private static final Pattern LATITUDE_PATTERN = Pattern.compile(NauticalConstants.POSITION_LATITUDE_PATTERN);
    private static final Pattern LONGITUDE_PATTERN = Pattern.compile(NauticalConstants.POSITION_LONGITUDE_PATTERN);

    private PositionUtils() {
    }

    public static double parseLatitude(String latitudeStr) {
        if (latitudeStr == null || latitudeStr.isBlank()) {
            throw new BusinessException(ErrorCode.POSITION_FORMAT_ERROR);
        }
        Matcher matcher = LATITUDE_PATTERN.matcher(latitudeStr.trim().toUpperCase());
        if (!matcher.matches()) {
            throw new BusinessException(ErrorCode.POSITION_FORMAT_ERROR.getCode(),
                    "纬度格式错误，应为：N/S DD°MM.M'，例如：N 31°14.5'");
        }
        String hemisphere = matcher.group(1);
        int degrees = Integer.parseInt(matcher.group(2));
        double minutes = Double.parseDouble(matcher.group(3));
        if (degrees > 90) {
            throw new BusinessException(ErrorCode.POSITION_FORMAT_ERROR.getCode(), "纬度度数不能超过90°");
        }
        if (minutes >= 60) {
            throw new BusinessException(ErrorCode.POSITION_FORMAT_ERROR.getCode(), "纬度分钟数不能超过60");
        }
        double decimal = degrees + minutes / 60.0;
        return "S".equals(hemisphere) ? -decimal : decimal;
    }

    public static double parseLongitude(String longitudeStr) {
        if (longitudeStr == null || longitudeStr.isBlank()) {
            throw new BusinessException(ErrorCode.POSITION_FORMAT_ERROR);
        }
        Matcher matcher = LONGITUDE_PATTERN.matcher(longitudeStr.trim().toUpperCase());
        if (!matcher.matches()) {
            throw new BusinessException(ErrorCode.POSITION_FORMAT_ERROR.getCode(),
                    "经度格式错误，应为：E/W DDD°MM.M'，例如：E 121°30.8'");
        }
        String hemisphere = matcher.group(1);
        int degrees = Integer.parseInt(matcher.group(2));
        double minutes = Double.parseDouble(matcher.group(3));
        if (degrees > 180) {
            throw new BusinessException(ErrorCode.POSITION_FORMAT_ERROR.getCode(), "经度度数不能超过180°");
        }
        if (minutes >= 60) {
            throw new BusinessException(ErrorCode.POSITION_FORMAT_ERROR.getCode(), "经度分钟数不能超过60");
        }
        double decimal = degrees + minutes / 60.0;
        return "W".equals(hemisphere) ? -decimal : decimal;
    }

    public static String formatLatitude(double decimal) {
        if (Math.abs(decimal) > 90) {
            throw new BusinessException(ErrorCode.POSITION_FORMAT_ERROR.getCode(), "纬度值超出范围：" + decimal);
        }
        String hemisphere = decimal >= 0 ? "N" : "S";
        double absDecimal = Math.abs(decimal);
        int degrees = (int) absDecimal;
        double minutes = (absDecimal - degrees) * 60;
        return String.format("%s %02d°%05.2f'", hemisphere, degrees, minutes);
    }

    public static String formatLongitude(double decimal) {
        if (Math.abs(decimal) > 180) {
            throw new BusinessException(ErrorCode.POSITION_FORMAT_ERROR.getCode(), "经度值超出范围：" + decimal);
        }
        String hemisphere = decimal >= 0 ? "E" : "W";
        double absDecimal = Math.abs(decimal);
        int degrees = (int) absDecimal;
        double minutes = (absDecimal - degrees) * 60;
        return String.format("%s %03d°%05.2f'", hemisphere, degrees, minutes);
    }

    public static JSONObject createPositionJson(String latitudeStr, String longitudeStr) {
        double lat = parseLatitude(latitudeStr);
        double lon = parseLongitude(longitudeStr);
        JSONObject json = new JSONObject();
        json.put("latitude", lat);
        json.put("longitude", lon);
        json.put("latitudeStr", formatLatitude(lat));
        json.put("longitudeStr", formatLongitude(lon));
        return json;
    }

    public static JSONObject createPositionJson(double latitude, double longitude) {
        JSONObject json = new JSONObject();
        json.put("latitude", latitude);
        json.put("longitude", longitude);
        json.put("latitudeStr", formatLatitude(latitude));
        json.put("longitudeStr", formatLongitude(longitude));
        return json;
    }

    public static double getLatitudeFromJson(JSONObject positionJson) {
        if (positionJson == null || !positionJson.containsKey("latitude")) {
            throw new BusinessException(ErrorCode.POSITION_FORMAT_ERROR);
        }
        return positionJson.getDoubleValue("latitude");
    }

    public static double getLongitudeFromJson(JSONObject positionJson) {
        if (positionJson == null || !positionJson.containsKey("longitude")) {
            throw new BusinessException(ErrorCode.POSITION_FORMAT_ERROR);
        }
        return positionJson.getDoubleValue("longitude");
    }

    public static String createGeoJsonLineString(java.util.List<JSONObject> positions) {
        JSONObject geojson = new JSONObject();
        geojson.put("type", "FeatureCollection");
        
        JSONObject feature = new JSONObject();
        feature.put("type", "Feature");
        
        JSONObject geometry = new JSONObject();
        geometry.put("type", "LineString");
        
        java.util.List<java.util.List<Double>> coordinates = new java.util.ArrayList<>();
        for (JSONObject pos : positions) {
            java.util.List<Double> coord = new java.util.ArrayList<>();
            coord.add(getLongitudeFromJson(pos));
            coord.add(getLatitudeFromJson(pos));
            coordinates.add(coord);
        }
        geometry.put("coordinates", coordinates);
        feature.put("geometry", geometry);
        feature.put("properties", new JSONObject());
        
        java.util.List<JSONObject> features = new java.util.ArrayList<>();
        features.add(feature);
        geojson.put("features", features);
        
        return JSON.toJSONString(geojson);
    }
}
