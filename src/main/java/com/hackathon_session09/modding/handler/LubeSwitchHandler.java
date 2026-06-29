package com.hackathon_session09.modding.handler;

import com.hackathon_session09.modding.ModService;
import com.hackathon_session09.modding.ModServiceHandler;
import com.hackathon_session09.modding.ModServiceType;
import org.springframework.stereotype.Component;

/**
 * Concrete Strategy — Xử lý dịch vụ bôi trơn switch (Lube Switch).
 *
 * Đơn giá: 3.000đ / switch — chất liệu: Krytox 205g0
 *
 * SRP: class này CHỈ tính giá dịch vụ lube switch.
 *      Logging do KeyboardModdingService đảm nhiệm.
 */
@Component
public class LubeSwitchHandler implements ModServiceHandler {

    private static final double PRICE_PER_SWITCH = 3_000;

    @Override
    public ModServiceType getSupportedType() {
        return ModServiceType.LUBE_SWITCH;
    }

    @Override
    public String getDescription() {
        return "Apply mỡ bôi trơn Krytox 205g0 cho từng switch";
    }

    @Override
    public double calculateCost(ModService mod) {
        return PRICE_PER_SWITCH * mod.getQuantity();
    }
}
