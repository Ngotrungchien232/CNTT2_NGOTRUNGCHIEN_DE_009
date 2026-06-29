package com.hackathon_session09.modding.handler;

import com.hackathon_session09.modding.ModService;
import com.hackathon_session09.modding.ModServiceHandler;
import com.hackathon_session09.modding.ModServiceType;
import org.springframework.stereotype.Component;

/**
 * Concrete Strategy — Xử lý dịch vụ cân bằng dây (Wire Balancing).
 *
 * ============================================================
 *  📌 ĐÂY LÀ VÍ DỤ MINH HOẠ CÁCH THÊM DỊCH VỤ MỚI
 * ============================================================
 *
 * Để thêm dịch vụ WIRE_BALANCING vào hệ thống:
 *   ✅ Chỉ tạo file này — @Component để Spring tự đăng ký
 *   ✅ KHÔNG sửa KeyboardModdingService
 *   ✅ KHÔNG sửa ModServiceHandlerRegistry
 *   ✅ KHÔNG sửa bất kỳ class nào khác
 *
 * Đơn giá: 20.000đ / dây (áp dụng cho bàn phím có dây detach)
 */
@Component
public class WireBalancingHandler implements ModServiceHandler {

    private static final double PRICE_PER_WIRE = 20_000;

    @Override
    public ModServiceType getSupportedType() {
        return ModServiceType.WIRE_BALANCING;
    }

    @Override
    public String getDescription() {
        return "Cân bằng và định tuyến lại dây nội bộ cho bàn phím detach";
    }

    @Override
    public double calculateCost(ModService mod) {
        return PRICE_PER_WIRE * mod.getQuantity();
    }
}
