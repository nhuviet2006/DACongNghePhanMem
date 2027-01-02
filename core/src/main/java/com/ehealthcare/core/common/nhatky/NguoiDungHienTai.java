package com.ehealthcare.core.common.nhatky;

import org.springframework.stereotype.Component;

/**
 * Nơi duy nhất trả lời "ai đang thao tác".
 * TODO (module auth): khi có đăng nhập, trả về mã tài khoản lấy từ phiên hoặc token.
 * Tạm thời trả về null, nhật ký vẫn ghi được vì cột ma_tai_khoan cho phép NULL.
 */
@Component
public class NguoiDungHienTai {

    public String maTaiKhoan() {
        return null;
    }
}
