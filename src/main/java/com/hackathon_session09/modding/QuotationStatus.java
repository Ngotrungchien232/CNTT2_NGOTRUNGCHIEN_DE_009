package com.hackathon_session09.modding;

/**
 * Enum trạng thái của báo giá.
 *
 * Thay thế magic string "DRAFT" / "CONFIRMED" / "CANCELLED"
 * bằng giá trị type-safe, giúp IDE và compiler kiểm tra tự động.
 */
public enum QuotationStatus {
    /** Báo giá nháp, chưa xác nhận */
    DRAFT,

    /** Khách hàng đã xác nhận */
    CONFIRMED,

    /** Đơn đã huỷ */
    CANCELLED
}
