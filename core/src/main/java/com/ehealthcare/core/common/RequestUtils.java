package com.ehealthcare.core.common;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.time.ZoneId;

public final class RequestUtils {
    public static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private RequestUtils() {}

    public static LocalDateTime nowVn() {
        return LocalDateTime.now(VN_ZONE);
    }

    public static String getClientIp(HttpServletRequest request) {
        if (request == null) return null;
        String xff = request.getHeader("X-Forwarded-For");
        String ip = (xff != null && !xff.isBlank())
                ? xff.split(",")[0].trim()
                : request.getRemoteAddr();
        if (ip == null) return null;
        return ip.length() > 45 ? ip.substring(0, 45) : ip; // khớp VARCHAR(45) của nhat_ky.dia_chi_ip
    }
}