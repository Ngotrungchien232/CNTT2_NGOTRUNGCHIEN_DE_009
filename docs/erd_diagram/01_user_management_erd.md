# ERD 01 — User Management

> **Mô tả:** Sơ đồ quan hệ thực thể cho phân hệ quản lý người dùng, phân quyền và hồ sơ thợ mod.
>
> **Công cụ render:** [Mermaid Live Editor](https://mermaid.live) hoặc GitHub Markdown

```mermaid
erDiagram
    users {
        BIGINT id PK
        VARCHAR username UK
        VARCHAR email UK
        VARCHAR password_hash
        VARCHAR full_name
        VARCHAR phone
        TEXT address
        VARCHAR avatar_url
        BOOLEAN is_active
        DATETIME created_at
        DATETIME updated_at
    }

    roles {
        BIGINT id PK
        VARCHAR name UK
        VARCHAR description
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
        TEXT bio
        DECIMAL rating
        INT total_orders
        BOOLEAN is_verified
    }

    users ||--o{ user_roles : "có"
    roles ||--o{ user_roles : "được gán cho"
    users ||--o| modder_profiles : "mở rộng (1-1)"
```

---

## Giải thích quan hệ

| Quan hệ | Kiểu | Mô tả |
|---------|------|-------|
| `users` ↔ `roles` | **n-n** qua `user_roles` | Một user có thể có nhiều role (vd: vừa là Builder vừa là Modder) |
| `users` ↔ `modder_profiles` | **1-0..1** | Chỉ user có role MODDER mới có profile này |

## Ba role chính

| Role | Mô tả | Quyền hạn |
|------|-------|-----------|
| `BUILDER` | Khách hàng thông thường | Duyệt sản phẩm, đặt hàng, yêu cầu mod |
| `MODDER` | Thợ mod | Nhận đơn mod, cập nhật tiến độ |
| `ADMIN` | Quản trị viên | Toàn quyền: quản lý user, sản phẩm, đơn hàng |
