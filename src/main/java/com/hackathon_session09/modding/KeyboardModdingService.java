package com.hackathon_session09.modding;

import org.slf4j.Logger;
<parameter name="CodeContent">package com.hackathon_session09.modding;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * ============================================================
 *  KeyboardModdingService — Phiên bản hoàn thiện OOP
 * ============================================================
 *
 * Tuân thủ đầy đủ các nguyên tắc SOLID:
 *
 *   S — SRP: class này chỉ điều phối luồng tính giá.
 *             Logging do service tự quản lý, không đẩy vào handler.
 *   O — OCP: thêm dịch vụ mới → không sửa class này.
 *   L — LSP: mọi handler đều thay thế được qua interface.
 *   I — ISP: ModServiceHandler chỉ khai báo method cần thiết.
 *   D — DIP: phụ thuộc abstraction (interface), không phụ thuộc concrete class.
 */
@Service
public class KeyboardModdingService {

    private static final Logger log = LoggerFactory.getLogger(KeyboardModdingService.class);

    private final ModServiceHandlerRegistry registry;

    public KeyboardModdingService(ModServiceHandlerRegistry registry) {
        this.registry = registry;
    }

    /**
     * Tính tổng chi phí custom cho một đơn hàng keyboard.
     *
     * Vòng lặp cốt lõi:
     *   1. Lấy handler từ registry theo type
     *   2. Log mô tả (trách nhiệm của service, không phải handler)
     *   3. Gọi calculateCost() — handler chỉ tính toán, không in log
     *
     * @param order đơn hàng cần tính báo giá
     * @return {@link Quotation} với tổng chi phí và trạng thái DRAFT
     * @throws UnsupportedModServiceException nếu có dịch vụ chưa được hỗ trợ
     */
    public Quotation calculateModdingCost(KeyboardOrder order) {
        log.info("Bắt đầu tính toán chi phí custom cho kit: {}", order.getKitName());

        double total = 0;

        for (ModService mod : order.getServices()) {
            ModServiceHandler handler = registry.resolve(mod.getType());

            // Service chịu trách nhiệm logging — handler chỉ tính toán (SRP)
            log.info("Xử lý [{}]: {}", mod.getType(), handler.getDescription());

            double cost = handler.calculateCost(mod);
            log.info("  → Chi phí: {}đ", String.format("%.0f", cost));

            total += cost;
        }

        log.info("Tổng chi phí cho đơn [{}]: {}đ", order.getId(), String.format("%.0f", total));

        return new Quotation(order.getId(), total, QuotationStatus.DRAFT);
    }
}
