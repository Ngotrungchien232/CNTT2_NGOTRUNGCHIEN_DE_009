package com.hackathon_session09.checkout;

/**
 * DTO chứa dữ liệu đầu vào từ client khi tạo đơn hàng.
 */
public class OrderRequest {

    private String userId;
    private double totalAmount;

    // ─── Constructor mặc định (dùng cho Jackson deserialization) ────────────
    public OrderRequest() {}

    public OrderRequest(String userId, double totalAmount) {
        this.userId = userId;
        this.totalAmount = totalAmount;
    }

    // ─── Getters & Setters ───────────────────────────────────────────────────
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
}
