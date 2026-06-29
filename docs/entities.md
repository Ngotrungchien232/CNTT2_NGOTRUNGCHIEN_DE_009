# Danh Sách Entities — Nền Tảng Thương Mại Điện Tử Phím Cơ

**Dự án:** Hackathon Session 09 — Mechanical Keyboard Community Platform  
**Phiên bản:** 1.0 | **Ngày:** 2026-06-29

---

## 📐 Quy ước thiết kế

- **Tất cả PK** đều dùng `BIGINT AUTO_INCREMENT` tên `id`
- **Timestamp** mặc định: `created_at DATETIME DEFAULT CURRENT_TIMESTAMP`, `updated_at DATETIME ON UPDATE CURRENT_TIMESTAMP`
- ⚠️ **Tuyệt đối không dùng array/JSON column** để lưu danh sách tương thích — chuẩn hóa quan hệ n-n qua bảng junction
- **Enum role/status** lưu bằng bảng lookup riêng để dễ mở rộng

---

## 1. 👤 Nhóm User & Role

### `users`
| Cột | Kiểu | Ràng buộc | Mô tả |
|-----|------|-----------|-------|
| `id` | BIGINT | PK, AUTO_INCREMENT | Khóa chính |
| `username` | VARCHAR(50) | UNIQUE, NOT NULL | Tên đăng nhập |
| `email` | VARCHAR(100) | UNIQUE, NOT NULL | Địa chỉ email |
| `password_hash` | VARCHAR(255) | NOT NULL | Mật khẩu đã bcrypt |
| `full_name` | VARCHAR(100) | | Họ và tên |
| `phone` | VARCHAR(15) | | Số điện thoại |
| `address` | TEXT | | Địa chỉ giao hàng mặc định |
| `avatar_url` | VARCHAR(255) | | Ảnh đại diện |
| `is_active` | BOOLEAN | DEFAULT TRUE | Trạng thái tài khoản |
| `created_at` | DATETIME | DEFAULT NOW() | Ngày tạo |
| `updated_at` | DATETIME | ON UPDATE NOW() | Ngày cập nhật |

### `roles`
| Cột | Kiểu | Ràng buộc | Mô tả |
|-----|------|-----------|-------|
| `id` | BIGINT | PK, AUTO_INCREMENT | Khóa chính |
| `name` | VARCHAR(20) | UNIQUE, NOT NULL | `BUILDER` / `MODDER` / `ADMIN` |
| `description` | VARCHAR(255) | | Mô tả quyền hạn |

### `user_roles` *(Junction n-n: users ↔ roles)*
| Cột | Kiểu | Ràng buộc | Mô tả |
|-----|------|-----------|-------|
| `user_id` | BIGINT | FK → users.id | Khóa ngoại |
| `role_id` | BIGINT | FK → roles.id | Khóa ngoại |
| `assigned_at` | DATETIME | DEFAULT NOW() | Ngày gán quyền |
| PK | — | `(user_id, role_id)` | Khóa chính tổ hợp |

### `modder_profiles` *(Mở rộng cho role MODDER)*
| Cột | Kiểu | Ràng buộc | Mô tả |
|-----|------|-----------|-------|
| `id` | BIGINT | PK, AUTO_INCREMENT | Khóa chính |
| `user_id` | BIGINT | FK → users.id, UNIQUE | 1-1 với user |
| `shop_name` | VARCHAR(100) | NOT NULL | Tên xưởng mod |
| `bio` | TEXT | | Giới thiệu |
| `rating` | DECIMAL(3,2) | DEFAULT 0.00 | Điểm đánh giá trung bình |
| `total_orders` | INT | DEFAULT 0 | Tổng đơn đã thực hiện |
| `is_verified` | BOOLEAN | DEFAULT FALSE | Đã xác minh tay nghề |

---

## 2. 🔧 Nhóm Inventory (Linh kiện)

### `switch_products`
| Cột | Kiểu | Ràng buộc | Mô tả |
|-----|------|-----------|-------|
| `id` | BIGINT | PK, AUTO_INCREMENT | Khóa chính |
| `name` | VARCHAR(100) | NOT NULL | Tên switch (vd: Gateron Yellow) |
| `brand` | VARCHAR(50) | NOT NULL | Thương hiệu |
| `switch_type_id` | BIGINT | FK → switch_types.id | Loại: linear/tactile/clicky |
| `actuation_force` | DECIMAL(5,2) | | Lực kích hoạt (gram-force) |
| `travel_distance` | DECIMAL(4,2) | | Hành trình (mm) |
| `price_per_unit` | DECIMAL(10,2) | NOT NULL | Giá mỗi switch |
| `stock_qty` | INT | DEFAULT 0 | Số lượng tồn kho |
| `description` | TEXT | | Mô tả chi tiết |
| `image_url` | VARCHAR(255) | | Ảnh sản phẩm |
| `is_active` | BOOLEAN | DEFAULT TRUE | Đang kinh doanh |
| `created_at` | DATETIME | DEFAULT NOW() | Ngày tạo |

### `switch_types` *(Lookup table)*
| Cột | Kiểu | Ràng buộc | Mô tả |
|-----|------|-----------|-------|
| `id` | BIGINT | PK | |
| `name` | VARCHAR(30) | UNIQUE, NOT NULL | `LINEAR` / `TACTILE` / `CLICKY` |
| `description` | VARCHAR(255) | | Mô tả loại switch |

### `keycap_sets`
| Cột | Kiểu | Ràng buộc | Mô tả |
|-----|------|-----------|-------|
| `id` | BIGINT | PK, AUTO_INCREMENT | Khóa chính |
| `name` | VARCHAR(100) | NOT NULL | Tên keycap set (vd: GMK Dracula) |
| `brand` | VARCHAR(50) | NOT NULL | Thương hiệu |
| `profile_id` | BIGINT | FK → keycap_profiles.id | Profile: SA/DSA/Cherry/OEM... |
| `material_id` | BIGINT | FK → keycap_materials.id | Chất liệu: ABS/PBT... |
| `colorway` | VARCHAR(100) | | Phối màu |
| `price` | DECIMAL(10,2) | NOT NULL | Giá cả bộ |
| `stock_qty` | INT | DEFAULT 0 | Tồn kho |
| `image_url` | VARCHAR(255) | | Ảnh |
| `is_active` | BOOLEAN | DEFAULT TRUE | |
| `created_at` | DATETIME | DEFAULT NOW() | |

### `keycap_profiles` *(Lookup)*
| Cột | Kiểu | Mô tả |
|-----|------|-------|
| `id` | BIGINT PK | |
| `name` | VARCHAR(20) UNIQUE | `SA` / `DSA` / `CHERRY` / `OEM` / `XDA` |
| `height_description` | VARCHAR(100) | Mô tả chiều cao profile |

### `keycap_materials` *(Lookup)*
| Cột | Kiểu | Mô tả |
|-----|------|-------|
| `id` | BIGINT PK | |
| `name` | VARCHAR(20) UNIQUE | `ABS` / `PBT` / `POM` |
| `description` | VARCHAR(100) | Đặc điểm vật liệu |

### `keyboard_kits`
| Cột | Kiểu | Ràng buộc | Mô tả |
|-----|------|-----------|-------|
| `id` | BIGINT | PK, AUTO_INCREMENT | Khóa chính |
| `name` | VARCHAR(100) | NOT NULL | Tên kit (vd: Keychron Q1) |
| `brand` | VARCHAR(50) | NOT NULL | Thương hiệu |
| `layout_id` | BIGINT | FK → keyboard_layouts.id | Layout: TKL/65%/75%/100% |
| `case_material_id` | BIGINT | FK → case_materials.id | Vật liệu vỏ |
| `pcb_type` | VARCHAR(20) | | `SOLDERED` / `HOTSWAP` |
| `mounting_style_id` | BIGINT | FK → mounting_styles.id | Kiểu lắp đặt |
| `price` | DECIMAL(10,2) | NOT NULL | Giá kit |
| `stock_qty` | INT | DEFAULT 0 | Tồn kho |
| `image_url` | VARCHAR(255) | | |
| `is_active` | BOOLEAN | DEFAULT TRUE | |
| `created_at` | DATETIME | DEFAULT NOW() | |

### `keyboard_layouts` *(Lookup)*
| Cột | Kiểu | Mô tả |
|-----|------|-------|
| `id` | BIGINT PK | |
| `name` | VARCHAR(20) UNIQUE | `100%` / `TKL` / `75%` / `65%` / `60%` / `40%` |
| `key_count` | INT | Số phím ước tính |

### `case_materials` *(Lookup)*
| Cột | Kiểu | Mô tả |
|-----|------|-------|
| `id` | BIGINT PK | |
| `name` | VARCHAR(30) UNIQUE | `ALUMINUM` / `POLYCARBONATE` / `ACRYLIC` / `ABS` |

### `mounting_styles` *(Lookup)*
| Cột | Kiểu | Mô tả |
|-----|------|-------|
| `id` | BIGINT PK | |
| `name` | VARCHAR(30) UNIQUE | `TRAY_MOUNT` / `TOP_MOUNT` / `GASKET_MOUNT` / `BURGER_MOUNT` |

---

### 🔗 Bảng Junction Tương Thích (Compatibility)

> ⚠️ **Yêu cầu cốt lõi:** Tuyệt đối KHÔNG dùng array/JSON để lưu tương thích. Mọi quan hệ đều chuẩn hóa thành bảng junction n-n.

### `switch_kit_compatibility` *(n-n: switch_products ↔ keyboard_kits)*
| Cột | Kiểu | Ràng buộc | Mô tả |
|-----|------|-----------|-------|
| `switch_id` | BIGINT | FK → switch_products.id | |
| `kit_id` | BIGINT | FK → keyboard_kits.id | |
| `note` | VARCHAR(255) | | Ghi chú tương thích |
| PK | — | `(switch_id, kit_id)` | |

### `keycap_kit_compatibility` *(n-n: keycap_sets ↔ keyboard_kits)*
| Cột | Kiểu | Ràng buộc | Mô tả |
|-----|------|-----------|-------|
| `keycap_id` | BIGINT | FK → keycap_sets.id | |
| `kit_id` | BIGINT | FK → keyboard_kits.id | |
| `note` | VARCHAR(255) | | Ghi chú tương thích |
| PK | — | `(keycap_id, kit_id)` | |

### `switch_keycap_compatibility` *(n-n: switch_products ↔ keycap_sets)*
| Cột | Kiểu | Ràng buộc | Mô tả |
|-----|------|-----------|-------|
| `switch_id` | BIGINT | FK → switch_products.id | |
| `keycap_id` | BIGINT | FK → keycap_sets.id | |
| `compatibility_level` | VARCHAR(20) | | `PERFECT` / `COMPATIBLE` / `LIMITED` |
| PK | — | `(switch_id, keycap_id)` | |

---

## 3. 🛒 Nhóm Order & Revenue

### `orders`
| Cột | Kiểu | Ràng buộc | Mô tả |
|-----|------|-----------|-------|
| `id` | BIGINT | PK, AUTO_INCREMENT | |
| `user_id` | BIGINT | FK → users.id | Người đặt hàng |
| `status` | VARCHAR(20) | NOT NULL | `PENDING` / `CONFIRMED` / `SHIPPED` / `DELIVERED` / `CANCELLED` |
| `total_amount` | DECIMAL(12,2) | NOT NULL | Tổng tiền |
| `discount_amount` | DECIMAL(10,2) | DEFAULT 0 | Giảm giá |
| `shipping_fee` | DECIMAL(10,2) | DEFAULT 0 | Phí vận chuyển |
| `note` | TEXT | | Ghi chú đơn hàng |
| `created_at` | DATETIME | DEFAULT NOW() | |
| `updated_at` | DATETIME | ON UPDATE NOW() | |

### `order_items`
| Cột | Kiểu | Ràng buộc | Mô tả |
|-----|------|-----------|-------|
| `id` | BIGINT | PK, AUTO_INCREMENT | |
| `order_id` | BIGINT | FK → orders.id | |
| `product_type` | VARCHAR(20) | NOT NULL | `SWITCH` / `KEYCAP` / `KIT` |
| `product_id` | BIGINT | NOT NULL | ID sản phẩm tương ứng |
| `quantity` | INT | NOT NULL | Số lượng |
| `unit_price` | DECIMAL(10,2) | NOT NULL | Giá tại thời điểm mua |
| `subtotal` | DECIMAL(12,2) | NOT NULL | `quantity * unit_price` |

### `revenue_records` *(Dùng cho Java 8 Stream Processing thống kê)*
| Cột | Kiểu | Ràng buộc | Mô tả |
|-----|------|-----------|-------|
| `id` | BIGINT | PK, AUTO_INCREMENT | |
| `order_id` | BIGINT | FK → orders.id, UNIQUE | 1-1 với order đã DELIVERED |
| `revenue_date` | DATE | NOT NULL | Ngày ghi nhận doanh thu |
| `gross_amount` | DECIMAL(12,2) | NOT NULL | Doanh thu gộp |
| `discount_applied` | DECIMAL(10,2) | DEFAULT 0 | Tổng giảm giá |
| `net_amount` | DECIMAL(12,2) | NOT NULL | Doanh thu thực |
| `category` | VARCHAR(20) | | `HARDWARE` / `MODDING` / `SHIPPING` |
| `created_at` | DATETIME | DEFAULT NOW() | |

---

## 4. 🔨 Nhóm Modding

### `modding_orders`
| Cột | Kiểu | Ràng buộc | Mô tả |
|-----|------|-----------|-------|
| `id` | BIGINT | PK, AUTO_INCREMENT | |
| `order_id` | BIGINT | FK → orders.id | Đơn hàng gốc |
| `modder_id` | BIGINT | FK → users.id | Thợ mod được chọn |
| `status` | VARCHAR(20) | | `PENDING` / `IN_PROGRESS` / `DONE` / `CANCELLED` |
| `total_cost` | DECIMAL(10,2) | | Tổng chi phí mod |
| `estimated_days` | INT | | Số ngày dự kiến hoàn thành |
| `note` | TEXT | | Yêu cầu đặc biệt |
| `created_at` | DATETIME | DEFAULT NOW() | |

### `modding_services`
| Cột | Kiểu | Ràng buộc | Mô tả |
|-----|------|-----------|-------|
| `id` | BIGINT | PK, AUTO_INCREMENT | |
| `modding_order_id` | BIGINT | FK → modding_orders.id | |
| `service_type` | VARCHAR(30) | NOT NULL | `LUBE_SWITCH` / `TAPE_MOD` / `CASE_FOAM` / `SOLDERING` / `WIRE_BALANCING` |
| `quantity` | INT | DEFAULT 1 | Số lượng (tính theo đơn vị) |
| `unit_price` | DECIMAL(10,2) | NOT NULL | Đơn giá dịch vụ |
| `subtotal` | DECIMAL(10,2) | NOT NULL | Thành tiền |

---

## 5. 🚚 Nhóm Shipping & Logistics

### `shipping_requests`
| Cột | Kiểu | Ràng buộc | Mô tả |
|-----|------|-----------|-------|
| `id` | BIGINT | PK, AUTO_INCREMENT | |
| `order_id` | BIGINT | FK → orders.id | Đơn hàng |
| `partner_id` | BIGINT | FK → logistics_partners.id | Đối tác vận chuyển |
| `sender_address` | TEXT | NOT NULL | Địa chỉ gửi |
| `recipient_address` | TEXT | NOT NULL | Địa chỉ nhận |
| `sender_lat` | DECIMAL(10,7) | | Tọa độ người gửi |
| `sender_lng` | DECIMAL(10,7) | | |
| `recipient_lat` | DECIMAL(10,7) | | Tọa độ người nhận |
| `recipient_lng` | DECIMAL(10,7) | | |
| `distance_km` | DECIMAL(6,2) | | Khoảng cách thực tế (km) |
| `service_type` | VARCHAR(20) | NOT NULL | `EXPRESS_MOTORBIKE` / `STANDARD` |
| `calculated_fee` | DECIMAL(10,2) | | Phí vận chuyển tính được |
| `status` | VARCHAR(20) | | `PENDING` / `PICKED_UP` / `IN_TRANSIT` / `DELIVERED` |
| `tracking_code` | VARCHAR(50) | | Mã vận đơn từ đối tác |
| `created_at` | DATETIME | DEFAULT NOW() | |

### `logistics_partners`
| Cột | Kiểu | Ràng buộc | Mô tả |
|-----|------|-----------|-------|
| `id` | BIGINT | PK, AUTO_INCREMENT | |
| `name` | VARCHAR(50) | UNIQUE, NOT NULL | `GHTK` / `GHN` / `VNPOST` |
| `api_endpoint` | VARCHAR(255) | NOT NULL | URL API gốc |
| `api_key_encrypted` | TEXT | NOT NULL | API key đã mã hóa AES |
| `is_active` | BOOLEAN | DEFAULT TRUE | Đang sử dụng |

### `shipping_rates` *(Tra phí theo khoảng cách — không hardcode)*
| Cột | Kiểu | Ràng buộc | Mô tả |
|-----|------|-----------|-------|
| `id` | BIGINT | PK, AUTO_INCREMENT | |
| `partner_id` | BIGINT | FK → logistics_partners.id | Đối tác |
| `service_type` | VARCHAR(20) | NOT NULL | `EXPRESS_MOTORBIKE` / `STANDARD` |
| `distance_min_km` | DECIMAL(6,2) | NOT NULL | Khoảng cách tối thiểu |
| `distance_max_km` | DECIMAL(6,2) | NOT NULL | Khoảng cách tối đa |
| `base_fee` | DECIMAL(10,2) | NOT NULL | Phí cơ bản |
| `fee_per_km` | DECIMAL(8,2) | DEFAULT 0 | Phí tăng thêm mỗi km |

### `shipment_tracking_events`
| Cột | Kiểu | Ràng buộc | Mô tả |
|-----|------|-----------|-------|
| `id` | BIGINT | PK, AUTO_INCREMENT | |
| `shipping_request_id` | BIGINT | FK → shipping_requests.id | |
| `event_status` | VARCHAR(30) | NOT NULL | `CREATED` / `PICKED_UP` / `AT_HUB` / `DELIVERED` |
| `description` | VARCHAR(255) | | Mô tả sự kiện |
| `location` | VARCHAR(100) | | Vị trí hiện tại |
| `event_time` | DATETIME | DEFAULT NOW() | Thời điểm sự kiện |

---

## 📊 Tổng hợp Entities

| # | Entity (Java Class) | Bảng DB | Nhóm | Loại |
|---|---------------------|---------|------|------|
| 1 | `User` | `users` | User & Role | Chính |
| 2 | `Role` | `roles` | User & Role | Chính |
| 3 | `UserRole` | `user_roles` | User & Role | Junction n-n |
| 4 | `ModderProfile` | `modder_profiles` | User & Role | Mở rộng 1-1 |
| 5 | `SwitchProduct` | `switch_products` | Inventory | Chính |
| 6 | `SwitchType` | `switch_types` | Inventory | Lookup |
| 7 | `KeycapSet` | `keycap_sets` | Inventory | Chính |
| 8 | `KeycapProfile` | `keycap_profiles` | Inventory | Lookup |
| 9 | `KeycapMaterial` | `keycap_materials` | Inventory | Lookup |
| 10 | `KeyboardKit` | `keyboard_kits` | Inventory | Chính |
| 11 | `KeyboardLayout` | `keyboard_layouts` | Inventory | Lookup |
| 12 | `CaseMaterial` | `case_materials` | Inventory | Lookup |
| 13 | `MountingStyle` | `mounting_styles` | Inventory | Lookup |
| 14 | `SwitchKitCompatibility` | `switch_kit_compatibility` | Inventory | Junction n-n |
| 15 | `KeycapKitCompatibility` | `keycap_kit_compatibility` | Inventory | Junction n-n |
| 16 | `SwitchKeycapCompatibility` | `switch_keycap_compatibility` | Inventory | Junction n-n |
| 17 | `Order` | `orders` | Order & Revenue | Chính |
| 18 | `OrderItem` | `order_items` | Order & Revenue | Chính |
| 19 | `RevenueRecord` | `revenue_records` | Order & Revenue | Chính |
| 20 | `ModdingOrder` | `modding_orders` | Modding | Chính |
| 21 | `ModdingService` | `modding_services` | Modding | Chính |
| 22 | `ShippingRequest` | `shipping_requests` | Shipping | Chính |
| 23 | `LogisticsPartner` | `logistics_partners` | Shipping | Chính |
| 24 | `ShippingRate` | `shipping_rates` | Shipping | Chính |
| 25 | `ShipmentTrackingEvent` | `shipment_tracking_events` | Shipping | Chính |

**Tổng: 25 Entities** — 3 bảng junction n-n | 6 bảng lookup | 16 bảng chính
