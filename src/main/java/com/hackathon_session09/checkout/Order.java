package com.hackathon_session09.checkout;

import jakarta.persistence.*;

/**
 * Entity JPA đại diện cho một đơn hàng phím cơ trong cơ sở dữ liệu.
 * Được map vào bảng `orders` trong MySQL.
 */
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "total_amount", nullable = false)
    private double totalAmount;

    @Column(name = "status", nullable = false)
    private String status;

    // ─── Constructor mặc định (JPA yêu cầu) ────────────────────────────────
    public Order() {}

    // ─── Constructor tiện ích ────────────────────────────────────────────────
    public Order(String userId, double totalAmount, String status) {
        this.userId = userId;
        this.totalAmount = totalAmount;
        this.status = status;
    }

    // ─── Getters & Setters ───────────────────────────────────────────────────
    public Long getId() { return id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
