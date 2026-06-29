# ERD 03 — Order & Revenue (Đơn Hàng & Thống Kê Doanh Thu)

> **Mô tả:** Sơ đồ quan hệ thực thể cho phân hệ đơn hàng, chi tiết đơn hàng, dịch vụ mod và bảng doanh thu phục vụ Java 8 Stream Processing.
>
> 📌 **Lưu ý triển khai:** Bảng `revenue_records` được thiết kế để truy vấn hàng loạt bằng `Stream<RevenueRecord>` → `groupingBy(RevenueRecord::getRevenueDate)` → `summingDouble(RevenueRecord::getNetAmount)` — **không dùng for/while loop**.

```mermaid
erDiagram
    users {
        BIGINT id PK
        VARCHAR username
        VARCHAR email
    }

    orders {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR status
        DECIMAL total_amount
        DECIMAL discount_amount
        DECIMAL shipping_fee
        TEXT note
        DATETIME created_at
        DATETIME updated_at
    }

    order_items {
        BIGINT id PK
        BIGINT order_id FK
        VARCHAR product_type
        BIGINT product_id
        INT quantity
        DECIMAL unit_price
        DECIMAL subtotal
    }

    modding_orders {
        BIGINT id PK
        BIGINT order_id FK
        BIGINT modder_id FK
        VARCHAR status
        DECIMAL total_cost
        INT estimated_days
        TEXT note
        DATETIME created_at
    }

    modding_services {
        BIGINT id PK
        BIGINT modding_order_id FK
        VARCHAR service_type
        INT quantity
        DECIMAL unit_price
        DECIMAL subtotal
    }

    revenue_records {
        BIGINT id PK
        BIGINT order_id FK
        DATE revenue_date
        DECIMAL gross_amount
        DECIMAL discount_applied
        DECIMAL net_amount
        VARCHAR category
        DATETIME created_at
    }

    users ||--o{ orders : "đặt hàng"
    orders ||--o{ order_items : "bao gồm"
    orders ||--o| modding_orders : "yêu cầu mod"
    users ||--o{ modding_orders : "thực hiện (modder)"
    modding_orders ||--o{ modding_services : "bao gồm dịch vụ"
    orders ||--o| revenue_records : "ghi nhận doanh thu"
```

---

## Giải thích quan hệ

| Quan hệ | Kiểu | Mô tả |
|---------|------|-------|
| `users` → `orders` | **1-n** | Một user có nhiều đơn hàng |
| `orders` → `order_items` | **1-n** | Một đơn hàng gồm nhiều dòng sản phẩm |
| `orders` → `modding_orders` | **1-0..1** | Đơn hàng có thể kèm yêu cầu mod |
| `users` → `modding_orders` | **1-n** | Một thợ mod thực hiện nhiều đơn mod |
| `modding_orders` → `modding_services` | **1-n** | Một đơn mod gồm nhiều dịch vụ |
| `orders` → `revenue_records` | **1-0..1** | Chỉ đơn DELIVERED mới có revenue record |

---

## Ví dụ Java 8 Stream Processing (Thống kê doanh thu)

```java
// Grouping doanh thu theo ngày — KHÔNG dùng for/while
Map<LocalDate, Double> revenueByDate = revenueRecords.stream()
    .collect(Collectors.groupingBy(
        RevenueRecord::getRevenueDate,
        Collectors.summingDouble(r -> r.getNetAmount().doubleValue())
    ));

// Grouping theo category
Map<String, Double> revenueByCategory = revenueRecords.stream()
    .collect(Collectors.groupingBy(
        RevenueRecord::getCategory,
        Collectors.summingDouble(r -> r.getNetAmount().doubleValue())
    ));

// Top 5 ngày doanh thu cao nhất
List<Map.Entry<LocalDate, Double>> top5Days = revenueByDate.entrySet().stream()
    .sorted(Map.Entry.<LocalDate, Double>comparingByValue().reversed())
    .limit(5)
    .collect(Collectors.toList());
```

## Trạng thái đơn hàng (Order Status Flow)

```
PENDING → CONFIRMED → SHIPPED → DELIVERED
    ↓           ↓          ↓
CANCELLED  CANCELLED  CANCELLED
```

| Status | Mô tả |
|--------|-------|
| `PENDING` | Vừa đặt, chờ xác nhận |
| `CONFIRMED` | Đã xác nhận, chuẩn bị hàng |
| `SHIPPED` | Đã giao cho shipper |
| `DELIVERED` | Giao thành công → tạo `revenue_record` |
| `CANCELLED` | Huỷ đơn |
