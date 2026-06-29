# ERD 02 — Inventory Management (Quản Lý Linh Kiện)

> **Mô tả:** Sơ đồ quan hệ thực thể cho phân hệ quản lý linh kiện phím cơ: Switch, Keycap Set, Keyboard Kit và các bảng tương thích chuẩn hóa n-n.
>
> ⚠️ **Lưu ý thiết kế quan trọng:** Tất cả danh sách tương thích đều được chuẩn hóa thành bảng junction riêng — **tuyệt đối không dùng array hay JSON column**.

```mermaid
erDiagram
    switch_types {
        BIGINT id PK
        VARCHAR name UK
        VARCHAR description
    }

    switch_products {
        BIGINT id PK
        VARCHAR name
        VARCHAR brand
        BIGINT switch_type_id FK
        DECIMAL actuation_force
        DECIMAL travel_distance
        DECIMAL price_per_unit
        INT stock_qty
        TEXT description
        VARCHAR image_url
        BOOLEAN is_active
        DATETIME created_at
    }

    keycap_profiles {
        BIGINT id PK
        VARCHAR name UK
        VARCHAR height_description
    }

    keycap_materials {
        BIGINT id PK
        VARCHAR name UK
        VARCHAR description
    }

    keycap_sets {
        BIGINT id PK
        VARCHAR name
        VARCHAR brand
        BIGINT profile_id FK
        BIGINT material_id FK
        VARCHAR colorway
        DECIMAL price
        INT stock_qty
        VARCHAR image_url
        BOOLEAN is_active
        DATETIME created_at
    }

    keyboard_layouts {
        BIGINT id PK
        VARCHAR name UK
        INT key_count
    }

    case_materials {
        BIGINT id PK
        VARCHAR name UK
    }

    mounting_styles {
        BIGINT id PK
        VARCHAR name UK
    }

    keyboard_kits {
        BIGINT id PK
        VARCHAR name
        VARCHAR brand
        BIGINT layout_id FK
        BIGINT case_material_id FK
        VARCHAR pcb_type
        BIGINT mounting_style_id FK
        DECIMAL price
        INT stock_qty
        VARCHAR image_url
        BOOLEAN is_active
        DATETIME created_at
    }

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

    switch_types ||--o{ switch_products : "phân loại"
    keycap_profiles ||--o{ keycap_sets : "định hình"
    keycap_materials ||--o{ keycap_sets : "cấu thành từ"
    keyboard_layouts ||--o{ keyboard_kits : "xác định bố cục"
    case_materials ||--o{ keyboard_kits : "vật liệu vỏ"
    mounting_styles ||--o{ keyboard_kits : "kiểu lắp đặt"

    switch_products ||--o{ switch_kit_compatibility : "tương thích với"
    keyboard_kits ||--o{ switch_kit_compatibility : "hỗ trợ switch"

    keycap_sets ||--o{ keycap_kit_compatibility : "tương thích với"
    keyboard_kits ||--o{ keycap_kit_compatibility : "hỗ trợ keycap"

    switch_products ||--o{ switch_keycap_compatibility : "ghép được với"
    keycap_sets ||--o{ switch_keycap_compatibility : "stem phù hợp"
```

---

## Giải thích quan hệ

| Bảng Junction | Quan hệ | Mô tả |
|---------------|---------|-------|
| `switch_kit_compatibility` | `switch_products` **n-n** `keyboard_kits` | Một switch tương thích với nhiều kit; một kit hỗ trợ nhiều loại switch |
| `keycap_kit_compatibility` | `keycap_sets` **n-n** `keyboard_kits` | Một bộ keycap phù hợp với nhiều kit layout khác nhau |
| `switch_keycap_compatibility` | `switch_products` **n-n** `keycap_sets` | Kiểm tra stem MX của switch có khớp với lỗ keycap không |

## Bảng Lookup (không hardcode)

| Bảng | Giá trị mẫu |
|------|-------------|
| `switch_types` | LINEAR, TACTILE, CLICKY |
| `keycap_profiles` | SA, DSA, CHERRY, OEM, XDA |
| `keycap_materials` | ABS, PBT, POM |
| `keyboard_layouts` | 100%, TKL, 75%, 65%, 60%, 40% |
| `case_materials` | ALUMINUM, POLYCARBONATE, ACRYLIC, ABS |
| `mounting_styles` | TRAY_MOUNT, TOP_MOUNT, GASKET_MOUNT, BURGER_MOUNT |
