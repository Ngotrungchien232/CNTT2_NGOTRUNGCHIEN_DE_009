package com.hackathon_session09.modding.handler;

import com.hackathon_session09.modding.ModService;
import com.hackathon_session09.modding.ModServiceHandler;
import com.hackathon_session09.modding.ModServiceType;
import org.springframework.stereotype.Component;

/**
 * Concrete Strategy — Xử lý dịch vụ Tape Mod cho PCB.
 *
 * Đơn giá cố định: 50.000đ / lần (3 lớp Tempest Tape Mod)
 */
@Component
public class TapeModHandler implements ModServiceHandler {

    private static final double FLAT_PRICE = 50_000;

    @Override
    public ModServiceType getSupportedType() {
        return ModServiceType.TAPE_MOD;
    }

    @Override
    public String getDescription() {
        return "Dán 3 lớp Tempest Tape Mod vào PCB để cải thiện âm thanh";
    }

    @Override
    public double calculateCost(ModService mod) {
        return FLAT_PRICE;
    }
}
