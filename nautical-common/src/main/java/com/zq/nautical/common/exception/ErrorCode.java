package com.zq.nautical.common.exception;

import lombok.Getter;

@Getter
public enum ErrorCode {

    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权访问"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    INTERNAL_ERROR(500, "服务器内部错误"),

    LOG_ENTRY_FREQUENCY_ERROR(10001, "航海日志记录间隔不足4小时"),
    NOON_REPORT_DAILY_ERROR(10002, "今日中午报已提交"),
    POSITION_FORMAT_ERROR(10003, "位置坐标格式错误"),
    SAFETY_EVENT_DELAY_ERROR(10004, "重大安全事件需在2小时内上报"),
    CERTIFICATE_EXPIRY_WARNING(10005, "船员证书即将到期"),
    HEAVY_WEATHER_WARNING(10006, "恶劣天气预警"),
    VOYAGE_STATUS_INVALID(10007, "航次状态流转无效"),
    VESSEL_NOT_FOUND(10008, "船舶不存在"),
    VOYAGE_NOT_FOUND(10009, "航次不存在"),
    CREW_NOT_FOUND(10010, "船员不存在"),
    PORT_NOT_FOUND(10011, "港口不存在");

    private final Integer code;
    private final String message;

    ErrorCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
