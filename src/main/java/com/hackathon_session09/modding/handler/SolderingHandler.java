package com.hackathon_session09.modding.handler;

import com.hackathon_session09.modding.ModService;
import com.hackathon_session09.modding.ModServiceHandler;
import com.hackathon_session09.modding.ModServiceType;
import org.springframework.stereotype.Component;

/**
 * Concrete Strategy — Xử lý dịch vụ hàn switch (Soldering).
 *
 * Đơn giá: 5.000đ / switch
 * Áp dụng cho Solder PCB (mạch hàn trực tiếp)
 */
@Component
public class SolderingHandler implements ModServiceHandler {

    private static final double PRICE_PER_SWITCH = 5_000;

    @Override
    public ModServiceType getSupportedType() {
        return ModServiceType.SOLDERING;
    }

    @Override
    public String getDescription() {
        return "Hàn switch trực tiếp lên mạch hàn (Solder PCB)";
    }

    @Override
    public double calculateCost(ModService mod) {
        return PRICE_PER_SWITCH * mod.getQuantity();
    }
}
