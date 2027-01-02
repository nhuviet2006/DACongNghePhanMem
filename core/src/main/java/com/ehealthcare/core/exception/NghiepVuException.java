package com.ehealthcare.core.exception;

import lombok.Getter;

/** Lỗi nghiệp vụ có thông báo tiếng Việt để hiện thẳng cho người dùng. */
@Getter
public class NghiepVuException extends RuntimeException {

    private final int code;

    public NghiepVuException(int code, String message) {
        super(message);
        this.code = code;
    }

    public static NghiepVuException khongHopLe(String message) {
        return new NghiepVuException(400, message);
    }

    public static NghiepVuException khongTimThay(String message) {
        return new NghiepVuException(404, message);
    }

    public static NghiepVuException xungDot(String message) {
        return new NghiepVuException(409, message);
    }
}
