package com.hackathon_session09.checkout;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller xử lý các yêu cầu HTTP cho tính năng chốt đơn hàng.
 * Endpoint: POST /api/orders
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final KeyboardOrderService keyboardOrderService;

    public OrderController(KeyboardOrderService keyboardOrderService) {
        this.keyboardOrderService = keyboardOrderService;
    }

    /**
     * API chốt đơn hàng – sử dụng Cách 1 (wrap sang RuntimeException).
     *
     * Khi InvoiceGenerationException được ném ra:
     *  - Spring @Transactional rollback giao dịch DB ✅
     *  - Controller bắt exception và trả về HTTP 500 với thông điệp lỗi ✅
     */
    @PostMapping
    public ResponseEntity<?> placeOrder(@RequestBody OrderRequest request) {
        try {
            OrderConfirmation confirmation = keyboardOrderService.placeOrder(request);
            return ResponseEntity.ok(confirmation);
        } catch (InvoiceGenerationException e) {
            // Ghi log chi tiết (trong production nên dùng SLF4J/Logback)
            System.err.println("❌ [ERROR] Lỗi tạo hóa đơn: " + e.getMessage());
            System.err.println("   Nguyên nhân gốc: " + e.getCause().getMessage());
            System.err.println("   → Giao dịch database đã được ROLLBACK.");

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Không thể hoàn tất đơn hàng: lỗi hệ thống khi tạo hóa đơn PDF. " +
                          "Giao dịch đã được hủy để đảm bảo toàn vẹn dữ liệu.");
        }
    }
}
