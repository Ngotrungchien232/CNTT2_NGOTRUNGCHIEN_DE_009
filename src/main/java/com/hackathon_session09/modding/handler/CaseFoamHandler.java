package com.hackathon_session09.modding.handler;

import com.hackathon_session09.modding.ModService;
import com.hackathon_session09.modding.ModServiceHandler;
import com.hackathon_session09.modding.ModServiceType;
import org.springframework.stereotype.Component;

/**
 * Concrete Strategy — Xử lý dịch vụ lót Case Foam.
 *
 * Đơn giá cố định: 100.000đ / lần (Poron foam cắt theo form case)
 */
@Component
public class CaseFoamHandler implements ModServiceHandler {

    private static final double FLAT_PRICE = 100_000;

    @Override
    public ModServiceType getSupportedType() {
        return ModServiceType.CASE_FOAM;
    }

    @Override
    public String getDescription() {
        return "Cắt và lót Poron foam vào đáy case để giảm âm vang";
    }

    @Override
    public double calculateCost(ModService mod) {
        return FLAT_PRICE;
    }
}
