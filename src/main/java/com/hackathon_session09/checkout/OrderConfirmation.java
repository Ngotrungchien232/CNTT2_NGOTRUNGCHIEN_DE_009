package com.hackathon_session09.checkout;

/**
 * DTO trả về cho client sau khi xử lý đơn hàng thành công.
 */
public class OrderConfirmation {

    private Long orderId;
    private String message;

    // ─── Constructor mặc định ────────────────────────────────────────────────
    public OrderConfirmation() {}

    public OrderConfirmation(Long orderId, String message) {
        this.orderId = orderId;
        this.message = message;
    }

    // ─── Getters & Setters ───────────────────────────────────────────────────
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
