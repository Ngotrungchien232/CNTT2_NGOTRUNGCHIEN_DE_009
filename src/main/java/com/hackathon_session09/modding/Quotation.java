package com.hackathon_session09.modding;

/**
 * Kết quả báo giá sau khi tính toán chi phí custom.
 *
 * Thiết kế Immutable:
 *   Quotation là kết quả tính toán — không nên thay đổi sau khi tạo.
 *   Dùng QuotationStatus enum thay vì magic string.
 */
public class Quotation {

    private final String orderId;
    private final double totalCost;
    private final QuotationStatus status;

    public Quotation(String orderId, double totalCost, QuotationStatus status) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Order ID không được rỗng");
        }
        if (totalCost < 0) {
            throw new IllegalArgumentException("Tổng chi phí không được âm: " + totalCost);
        }
        if (status == null) {
            throw new IllegalArgumentException("Trạng thái không được null");
        }
        this.orderId = orderId;
        this.totalCost = totalCost;
        this.status = status;
    }

    public String getOrderId() {
        return orderId;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public QuotationStatus getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return "Quotation{orderId='" + orderId + "', totalCost=" + totalCost + ", status=" + status + "}";
    }
}
