package com.ehealthcare.core.danhmuc.dto;

import java.util.List;

public record BenhNhanChiTietResponse(
        BenhNhanResponse hanhChinh,
        List<TheBaoHiemResponse> theBaoHiem,
        List<LuotKhamResponse> lichSuKham) {
}
