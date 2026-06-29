# ERD 05 — Full System (Toàn Bộ Hệ Thống)

> **Mô tả:** Sơ đồ ERD tổng hợp toàn bộ hệ thống nền tảng thương mại điện tử phím cơ — kết nối tất cả 5 phân hệ: User & Role, Inventory, Order & Revenue, Modding, Shipping & Logistics.
>
> 💡 **Tip:** Để dễ đọc hơn, nên xem từng ERD phân hệ trước (`01_` → `04_`) rồi mới xem sơ đồ tổng này.

```mermaid
erDiagram
    %% ============ USER & ROLE ============
    users {
        BIGINT id PK
        VARCHAR username UK
        VARCHAR email UK
        VARCHAR password_hash
        VARCHAR full_name
        VARCHAR phone
        BOOLEAN is_active
        DATETIME created_at
    }
    roles {
        BIGINT id PK
        VARCHAR name UK
    }
    user_roles {
        BIGINT user_id FK
        BIGINT role_id FK
        DATETIME assigned_at
    }
    modder_profiles {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR shop_name
        DECIMAL rating
        BOOLEAN is_verified
    }

    %% ============ INVENTORY — LOOKUP ============
    switch_types {
        BIGINT id PK
        VARCHAR name UK
    }
    keycap_profiles {
        BIGINT id PK
        VARCHAR name UK
    }
    keycap_materials {
        BIGINT id PK
        VARCHAR name UK
    }
    keyboard_layouts {
        BIGINT id PK
        VARCHAR name UK
    }
    case_materials {
        BIGINT id PK
        VARCHAR name UK
    }
    mounting_styles {
        BIGINT id PK
        VARCHAR name UK
    }

    %% ============ INVENTORY — PRODUCTS ============
    switch_products {
        BIGINT id PK
        VARCHAR name
        VARCHAR brand
        BIGINT switch_type_id FK
        DECIMAL price_per_unit
        INT stock_qty
        BOOLEAN is_active
    }
    keycap_sets {
        BIGINT id PK
        VARCHAR name
        VARCHAR brand
        BIGINT profile_id FK
        BIGINT material_id FK
        DECIMAL price
        INT stock_qty
        BOOLEAN is_active
    }
    keyboard_kits {
        BIGINT id PK
        VARCHAR name
        VARCHAR brand
        BIGINT layout_id FK
        BIGINT case_material_id FK
        BIGINT mounting_style_id FK
        VARCHAR pcb_type
        DECIMAL price
        INT stock_qty
        BOOLEAN is_active
    }

    %% ============ COMPATIBILITY — JUNCTION n-n ============
    switch_kit_compatibility {
        BIGINT switch_id FK
        BIGINT kit_id FK
        VARCHAR note
    }
    keycap_kit_compatibility {
        BIGINT keycap_id FK
        BIGINT kit_id FK
        VARCHAR note
    }
    switch_keycap_compatibility {
        BIGINT switch_id FK
        BIGINT keycap_id FK
        VARCHAR compatibility_level
    }

    %% ============ ORDER & REVENUE ============
    orders {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR status
        DECIMAL total_amount
        DECIMAL discount_amount
        DECIMAL shipping_fee
        DATETIME created_at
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
    revenue_records {
        BIGINT id PK
        BIGINT order_id FK
        DATE revenue_date
        DECIMAL gross_amount
        DECIMAL net_amount
        VARCHAR category
    }

    %% ============ MODDING ============
    modding_orders {
        BIGINT id PK
        BIGINT order_id FK
        BIGINT modder_id FK
        VARCHAR status
        DECIMAL total_cost
        INT estimated_days
    }
    modding_services {
        BIGINT id PK
        BIGINT modding_order_id FK
        VARCHAR service_type
        INT quantity
        DECIMAL unit_price
        DECIMAL subtotal
    }

    %% ============ SHIPPING ============
    logistics_partners {
        BIGINT id PK
        VARCHAR name UK
        VARCHAR api_endpoint
        BOOLEAN is_active
    }
    shipping_rates {
        BIGINT id PK
        BIGINT partner_id FK
        VARCHAR service_type
        DECIMAL distance_min_km
        DECIMAL distance_max_km
        DECIMAL base_fee
        DECIMAL fee_per_km
    }
    shipping_requests {
        BIGINT id PK
        BIGINT order_id FK
        BIGINT partner_id FK
        DECIMAL distance_km
        VARCHAR service_type
        DECIMAL calculated_fee
        VARCHAR status
        VARCHAR tracking_code
    }
    shipment_tracking_events {
        BIGINT id PK
        BIGINT shipping_request_id FK
        VARCHAR event_status
        VARCHAR location
        DATETIME event_time
    }

    %% ============ RELATIONSHIPS ============

    %% User & Role
    users ||--o{ user_roles : "có role"
    roles ||--o{ user_roles : "gán cho"
    users ||--o| modder_profiles : "mở rộng"

    %% Inventory lookups
    switch_types ||--o{ switch_products : "phân loại"
    keycap_profiles ||--o{ keycap_sets : "định hình"
    keycap_materials ||--o{ keycap_sets : "chất liệu"
    keyboard_layouts ||--o{ keyboard_kits : "bố cục"
    case_materials ||--o{ keyboard_kits : "vật liệu vỏ"
    mounting_styles ||--o{ keyboard_kits : "kiểu lắp"

    %% Compatibility n-n
    switch_products ||--o{ switch_kit_compatibility : ""
    keyboard_kits ||--o{ switch_kit_compatibility : ""
    keycap_sets ||--o{ keycap_kit_compatibility : ""
    keyboard_kits ||--o{ keycap_kit_compatibility : ""
    switch_products ||--o{ switch_keycap_compatibility : ""
    keycap_sets ||--o{ switch_keycap_compatibility : ""

    %% Order & Revenue
    users ||--o{ orders : "đặt hàng"
    orders ||--o{ order_items : "gồm"
    orders ||--o| revenue_records : "tạo doanh thu"

    %% Modding
    orders ||--o| modding_orders : "yêu cầu mod"
    users ||--o{ modding_orders : "thực hiện (modder)"
    modding_orders ||--o{ modding_services : "gồm dịch vụ"

    %% Shipping
    orders ||--o| shipping_requests : "vận chuyển"
    logistics_partners ||--o{ shipping_requests : "thực hiện"
    logistics_partners ||--o{ shipping_rates : "bảng giá"
    shipping_requests ||--o{ shipment_tracking_events : "theo dõi"
```

---

## Tổng quan kiến trúc hệ thống

### Số lượng thực thể

| Phân hệ | Số bảng | Ghi chú |
|---------|---------|---------|
| User & Role | 4 | 1 junction, 1 mở rộng 1-1 |
| Inventory | 12 | 3 junction n-n, 6 lookup, 3 product |
| Order & Revenue | 3 | Phục vụ Java 8 Stream Processing |
| Modding | 2 | Liên kết orders ↔ users (modder) |
| Shipping | 4 | Tích hợp GHTK API |
| **Tổng** | **25** | |

### Điểm đặc biệt thiết kế

| Yêu cầu | Giải pháp |
|---------|-----------|
| Không dùng array cho tương thích | 3 bảng junction n-n riêng biệt |
| Thống kê doanh thu | `revenue_records` + Java 8 `groupingBy` Streams |
| Tích hợp logistics API | `logistics_partners` + `shipping_rates` + GHTK REST |
| Phân quyền 3 role | `user_roles` junction + `modder_profiles` |
