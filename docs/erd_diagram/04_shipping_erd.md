# ERD 04 — Shipping & Logistics (Vận Chuyển & Tích Hợp GHTK)

> **Mô tả:** Sơ đồ quan hệ thực thể cho phân hệ giao tiếp với đối tác logistics (GHTK), tra cứu phí ship hỏa tốc xe máy theo khoảng cách.
>
> 📌 **Luồng hoạt động:** Khi đơn hàng được CONFIRMED → hệ thống gọi GHTK API → tra bảng `shipping_rates` theo `distance_km` → tạo `shipping_request` → theo dõi qua `shipment_tracking_events`.

```mermaid
erDiagram
    orders {
        BIGINT id PK
        VARCHAR status
        DECIMAL total_amount
    }

    logistics_partners {
        BIGINT id PK
        VARCHAR name UK
        VARCHAR api_endpoint
        TEXT api_key_encrypted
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
        TEXT sender_address
        TEXT recipient_address
        DECIMAL sender_lat
        DECIMAL sender_lng
        DECIMAL recipient_lat
        DECIMAL recipient_lng
        DECIMAL distance_km
        VARCHAR service_type
        DECIMAL calculated_fee
        VARCHAR status
        VARCHAR tracking_code
        DATETIME created_at
    }

    shipment_tracking_events {
        BIGINT id PK
        BIGINT shipping_request_id FK
        VARCHAR event_status
        VARCHAR description
        VARCHAR location
        DATETIME event_time
    }

    orders ||--o| shipping_requests : "được vận chuyển"
    logistics_partners ||--o{ shipping_requests : "thực hiện"
    logistics_partners ||--o{ shipping_rates : "định giá"
    shipping_requests ||--o{ shipment_tracking_events : "theo dõi"
```

---

## Giải thích quan hệ

| Quan hệ | Kiểu | Mô tả |
|---------|------|-------|
| `orders` → `shipping_requests` | **1-0..1** | Một đơn hàng có một yêu cầu vận chuyển |
| `logistics_partners` → `shipping_requests` | **1-n** | Một đối tác xử lý nhiều yêu cầu vận chuyển |
| `logistics_partners` → `shipping_rates` | **1-n** | Mỗi đối tác có bảng giá riêng theo khoảng cách |
| `shipping_requests` → `shipment_tracking_events` | **1-n** | Mỗi chuyến hàng có nhiều sự kiện theo dõi |

---

## Tích hợp GHTK API — Hỏa Tốc Nội Thành Xe Máy

### Endpoint tra phí

```
GET https://services.giaohangtietkiem.vn/services/shipment/fee
    ?token={API_KEY}
    &pick_address={sender_address}
    &pick_province=Hà Nội
    &address={recipient_address}
    &province=Hà Nội
    &weight=1000
    &deliver_option=none   ← hỏa tốc = "1h"
    &tags[]=1              ← 1 = hỏa tốc
```

### Response mẫu (GHTK)

```json
{
  "success": true,
  "message": "OK",
  "fee": {
    "name": "Hỏa tốc",
    "fee": 35000,
    "insurance_fee": 0,
    "delivery_type": "EXPRESS",
    "estimated_pick_time": "2h",
    "estimated_deliver_time": "2h",
    "ship_fee_only": 35000
  }
}
```

### Logic tra bảng `shipping_rates` (fallback khi không gọi được API)

```java
// Tìm mức phí phù hợp theo khoảng cách — dùng Stream, không dùng for
Optional<ShippingRate> rate = shippingRates.stream()
    .filter(r -> r.getPartnerId().equals(partnerId))
    .filter(r -> r.getServiceType().equals("EXPRESS_MOTORBIKE"))
    .filter(r -> distanceKm >= r.getDistanceMinKm()
              && distanceKm <= r.getDistanceMaxKm())
    .findFirst();

double fee = rate
    .map(r -> r.getBaseFee() + (distanceKm - r.getDistanceMinKm()) * r.getFeePerKm())
    .orElseThrow(() -> new ShippingRateNotFoundException(distanceKm));
```

### Bảng mẫu `shipping_rates` (GHTK Express Motorbike)

| Khoảng cách | Phí cơ bản | Phí/km thêm |
|-------------|-----------|-------------|
| 0 – 2 km | 15,000đ | 0đ |
| 2 – 5 km | 25,000đ | 3,000đ/km |
| 5 – 10 km | 40,000đ | 4,000đ/km |
| 10 – 20 km | 70,000đ | 5,000đ/km |
| > 20 km | Không hỗ trợ hỏa tốc | — |

### Trạng thái theo dõi (Tracking Event Flow)

```
CREATED → PICKED_UP → AT_HUB → IN_TRANSIT → DELIVERED
                                     ↓
                               FAILED_DELIVERY → RE_DELIVERY
```
