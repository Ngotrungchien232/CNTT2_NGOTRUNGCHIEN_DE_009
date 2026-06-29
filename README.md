# Hackathon Session 09 — Báo Cáo Phần 1

**Môn:** IT206 | **Khoá:** HN_KS24_CNTT2 | **Session:** 09

---

## Phần 1: Tái cấu trúc hệ thống tính phí Keyboard Modding

### Vấn đề ban đầu

Code gốc trong `KeyboardModdingService` đang dùng chuỗi `if-else` để xử lý từng loại dịch vụ, vi phạm nguyên tắc **Open/Closed Principle (OCP)**:

```java
public Quotation calculateModdingCost(KeyboardOrder order) {
    double total = 0;
    for (ModService mod : order.getServices()) {
        String type = mod.getType();
        if (type.equals("LUBE_SWITCH")) {
            total += 3000 * mod.getQuantity();
        } else if (type.equals("TAPE_MOD")) {
            total += 50000;
        } else if (type.equals("CASE_FOAM")) {
            total += 100000;
        } else if (type.equals("SOLDERING")) {
            total += 5000 * mod.getQuantity();
        } else {
            throw new RuntimeException("Dịch vụ mod này chưa được xưởng hỗ trợ");
        }
    }
    return new Quotation(order.getId(), total, "DRAFT");
}
```

> **Hệ quả:** Mỗi lần thêm dịch vụ mới lại phải vào sửa thẳng hàm `calculateModdingCost()` — rất dễ gây lỗi và khó bảo trì.

---

## Lịch sử chat với AI

---

**Bước 1 — Xác định vấn đề và yêu cầu tái cấu trúc**

> **Tôi:**
>
> Tôi có đoạn code sau trong `KeyboardModdingService`, hàm `calculateModdingCost` đang dùng chuỗi `if-else` để xử lý từng loại dịch vụ mod. Vấn đề là mỗi khi cần thêm dịch vụ mới (ví dụ `WIRE_BALANCING`) thì bắt buộc phải vào sửa trực tiếp hàm này — thêm thêm một nhánh `else if` nữa. Thầy giáo nói đây là vi phạm nguyên tắc **Open/Closed Principle (OCP)** trong SOLID.
>
> Yêu cầu: tái cấu trúc lại bằng Design Pattern sao cho:
> - Thêm dịch vụ mới không cần chạm vào vòng lặp hoặc hàm `calculateModdingCost`
> - Code mới viết vào package `modding`
>
> Design Pattern nào phù hợp và cấu trúc cụ thể sẽ như thế nào?

---

**Bước 2 — Kiểm tra chất lượng code sau khi AI đề xuất cấu trúc**

> **Tôi:**
>
> Code AI vừa đề xuất áp dụng Strategy Pattern với `ModServiceHandler` interface và `ModServiceHandlerRegistry` trông ổn về mặt loại bỏ `if-else`. Nhưng tôi muốn kiểm tra kỹ hơn:
>
> - `type` hiện đang là `String` thô — nếu tôi gõ `"LUBE_SWITH"` (typo) thì lỗi chỉ phát hiện lúc runtime, không phải compile time. Có cách nào để compiler bắt lỗi sớm hơn không?
> - Tôi thấy trong mỗi `handle()` method vừa có `System.out.println` vừa tính tiền — có vi phạm **Single Responsibility Principle (SRP)** không?
> - `ModService` đang có cả getter lẫn setter — dữ liệu có thể bị thay đổi ngoài ý muốn sau khi object được tạo, có nên làm immutable không?
> - Chuỗi `"DRAFT"` đang được hardcode trong `Quotation` — đây có phải magic string cần xử lý không?
>
> Code hiện tại có đảm bảo chuẩn OOP và dễ bảo trì chưa? Cần sửa gì thêm?

---

**Bước 3 — Yêu cầu áp dụng toàn bộ các chỉnh sửa**

> **Tôi:**
>
> Tôi đồng ý với tất cả 4 điểm cần cải thiện vừa phân tích:
> 1. Dùng `enum ModServiceType` thay cho `String` thô để compiler kiểm tra sớm
> 2. Tách `handle()` thành `getDescription()` + `calculateCost()` để đúng SRP
> 3. Làm `ModService` immutable — bỏ setter, thêm validation trong constructor
> 4. Dùng `enum QuotationStatus` thay cho magic string `"DRAFT"`
>
> Hãy áp dụng tất cả vào code thực tế và viết toàn bộ các file hoàn chỉnh vào package `modding`.

---

## Phần 2: Debugging Bảo Mật & Xử Lý Lỗi Hệ Thống

---

### Vấn đề ban đầu

Ứng dụng web sử dụng **Spring Boot** + **Spring Data JPA** + **MySQL**. Trong tính năng chốt đơn hàng, hệ thống cần thực hiện **2 tác vụ trong cùng một giao dịch (transaction)**:

1. Lưu thông tin đơn hàng vào database
2. Tự động sinh file biên lai điện tử (PDF) lưu xuống ổ cứng máy chủ

Code gốc bị lỗi:

```java
@Service
public class KeyboardOrderService {
    private final OrderRepository orderRepository;

    public KeyboardOrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional
    public OrderConfirmation placeOrder(OrderRequest request) throws IOException {
        System.out.println("Bắt đầu xử lý đơn hàng phím cơ cho user: " + request.getUserId());

        Order newOrder = new Order(request.getUserId(), request.getTotalAmount(), "PENDING");

        // Bước 1: Lưu đơn hàng vào Database MySQL
        orderRepository.save(newOrder);

        // Bước 2: Giả lập tiến trình sinh file hóa đơn PDF và lưu xuống ổ đĩa
        generateInvoicePdf(newOrder);

        return new OrderConfirmation(newOrder.getId(), "SUCCESS");
    }

    private void generateInvoicePdf(Order order) throws IOException {
        throw new IOException("Không thể ghi file hóa đơn PDF vào hệ thống lưu trữ");
    }
}
```

> **Sự cố:** `generateInvoicePdf` ném ra `IOException`, nhưng database **vẫn lưu thành công** thay vì hủy giao dịch → vi phạm tính toàn vẹn dữ liệu (DB có record nhưng file PDF không tồn tại).

---

### Lịch sử chat với AI

---

**Bước 1 — Mô tả triệu chứng và đặt câu hỏi về rollback**

> **Tôi:**
>
> Tôi đang gặp vấn đề với `@Transactional` trong Spring Boot. Trong tính năng chốt đơn hàng, tôi cần đảm bảo 2 việc xảy ra trong cùng một giao dịch:
> - Lưu đơn hàng vào MySQL
> - Sinh file PDF hóa đơn và lưu xuống ổ cứng máy chủ
>
> Tôi dùng `@Transactional` với kỳ vọng rằng nếu bước 2 thất bại thì bước 1 sẽ bị hủy (rollback). Nhưng khi `generateInvoicePdf` ném `IOException`, database vẫn lưu thành công — không có rollback nào xảy ra. Kết quả là DB có record nhưng không có file PDF tương ứng, dữ liệu bị mất đồng bộ.
>
> Code hiện tại:
> ```java
> @Transactional
> public OrderConfirmation placeOrder(OrderRequest request) throws IOException {
>     orderRepository.save(newOrder);
>     generateInvoicePdf(newOrder); // ném IOException
>     return new OrderConfirmation(newOrder.getId(), "SUCCESS");
> }
>
> private void generateInvoicePdf(Order order) throws IOException {
>     throw new IOException("Không thể ghi file PDF");
> }
> ```
>
> Tại sao `@Transactional` không rollback khi `IOException` xảy ra? Root cause ở đâu?

---

**Bước 2 — Đào sâu vào lý do thiết kế của Spring**

> **Tôi:**
>
> AI giải thích rằng Spring `@Transactional` mặc định chỉ rollback với `RuntimeException` (Unchecked), còn `IOException` là Checked Exception nên Spring vẫn commit. Tôi hiểu cơ chế rồi nhưng tôi muốn hiểu sâu hơn lý do:
>
> Tại sao Spring lại thiết kế theo hướng đó? Nghe có vẻ rất counter-intuitive — `IOException` khi ghi file rõ ràng là lỗi nghiêm trọng, tại sao lại không rollback? Quyết định thiết kế này xuất phát từ đâu?

---

**Bước 3 — Yêu cầu giải thích lý thuyết và đề xuất giải pháp**

> **Tôi:**
>
> Tôi muốn nắm chắc lý thuyết trước khi sửa. Hãy giải thích rõ:
>
> 1. Sự khác biệt cụ thể giữa **Checked Exception** và **Unchecked Exception** trong Java là gì? Kế thừa từ đâu, compiler xử lý khác nhau như thế nào?
> 2. Vẽ cây phân cấp `Throwable` để tôi hình dung rõ `IOException` nằm ở đâu so với `RuntimeException`
> 3. Có bao nhiêu cách để fix vấn đề rollback này? Liệt kê từng cách với ưu nhược điểm

---

**Bước 4 — Chọn giải pháp và yêu cầu viết code hoàn chỉnh**

> **Tôi:**
>
> Sau khi nghe 2 cách:
> - Cách 1: Tạo `InvoiceGenerationException extends RuntimeException` để wrap `IOException`
> - Cách 2: Dùng `@Transactional(rollbackFor = IOException.class)`
>
> Tôi muốn biết cách nào production-safe hơn và tại sao. Sau đó hãy viết toàn bộ code hoàn chỉnh vào package `checkout` gồm: Entity, Repository, DTO, Exception, Service (cả 2 cách để so sánh), và Controller.

---

### Kết quả — Code đã sửa hoàn chỉnh

#### `InvoiceGenerationException.java` — Chìa khóa fix lỗi

```java
package com.hackathon_session09.checkout;

/**
 * Custom Unchecked Exception bọc IOException.
 * Kế thừa RuntimeException → Spring @Transactional tự động ROLLBACK.
 */
public class InvoiceGenerationException extends RuntimeException {
    public InvoiceGenerationException(String message, Throwable cause) {
        super(message, cause);
    }
}
```

#### `KeyboardOrderService.java` — Cách 1 (khuyến nghị)

```java
package com.hackathon_session09.checkout;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.io.IOException;

@Service
public class KeyboardOrderService {

    private final OrderRepository orderRepository;

    public KeyboardOrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    // ✅ Cách 1: @Transactional không thay đổi, InvoiceGenerationException tự rollback
    @Transactional
    public OrderConfirmation placeOrder(OrderRequest request) {
        Order newOrder = new Order(request.getUserId(), request.getTotalAmount(), "PENDING");
        orderRepository.save(newOrder);

        generateInvoicePdf(newOrder); // Nếu lỗi → RuntimeException → ROLLBACK ✅

        return new OrderConfirmation(newOrder.getId(), "SUCCESS");
    }

    // ✅ Cách 2: Dùng rollbackFor để chỉ định tường minh
    @Transactional(rollbackFor = IOException.class)
    public OrderConfirmation placeOrderAlternative(OrderRequest request) throws IOException {
        Order newOrder = new Order(request.getUserId(), request.getTotalAmount(), "PENDING");
        orderRepository.save(newOrder);

        generateInvoicePdfChecked(newOrder); // IOException → ROLLBACK vì rollbackFor ✅

        return new OrderConfirmation(newOrder.getId(), "SUCCESS");
    }

    // Helper Cách 1: wrap IOException → RuntimeException
    private void generateInvoicePdf(Order order) {
        try {
            throw new IOException("Không thể ghi file hóa đơn PDF vào hệ thống lưu trữ");
        } catch (IOException e) {
            throw new InvoiceGenerationException(
                "Lỗi sinh hóa đơn PDF cho đơn hàng ID=" + order.getId(), e);
        }
    }

    // Helper Cách 2: ném trực tiếp IOException (Checked)
    private void generateInvoicePdfChecked(Order order) throws IOException {
        throw new IOException("Không thể ghi file hóa đơn PDF vào hệ thống lưu trữ");
    }
}
```

---


---

# Phần 3: Phân Tích và Thiết Kế Hệ Thống với AI

**Bối cảnh dự án (Mock Project):** Nền tảng thương mại điện tử và cộng đồng chuyên dụng cho dân chơi phím cơ — **MechKeys Hub Platform**

---

## 3.1 Đề Xuất Giải Pháp Công Nghệ

### Lịch sử chat với AI

---

**Bước 1 — Mô tả yêu cầu hệ thống và hỏi về tech stack**

> **Tôi:**
>
> Tôi đang thiết kế một nền tảng e-commerce + cộng đồng chuyên biệt cho dân phím cơ. Hệ thống có 3 loại người dùng:
> - **Builder** (khách hàng): mua linh kiện, đặt dịch vụ mod, theo dõi đơn hàng
> - **Modder** (thợ mod): nhận đơn mod, báo giá, cập nhật trạng thái
> - **Admin**: quản lý toàn bộ danh mục, doanh thu, đối tác vận chuyển
>
> Các tính năng cốt lõi:
> - Quản lý danh mục linh kiện: switch, keycap set, keyboard kit — có quan hệ tương thích lẫn nhau (switch nào dùng được với kit nào, keycap profile nào khớp với switch stem nào)
> - Thống kê doanh thu theo ngày/tháng/loại sản phẩm bằng Java 8 Streams
> - Tích hợp API ship hỏa tốc của GHTK
>
> Tôi đang dùng Spring Boot. Đề xuất stack công nghệ đầy đủ (database, ORM, auth, cache, HTTP client) và lý do chọn từng thứ.

---

**Bước 2 — Thách thức đề xuất dùng MongoDB thay MySQL cho inventory**

> **Tôi:**
>
> AI đề xuất MySQL với bảng junction để lưu quan hệ tương thích n-n giữa switch và kit. Nhưng tôi thấy cách đó rườm rà. Tại sao không dùng MongoDB?
>
> Tôi nghĩ có thể lưu trực tiếp như này trong document MongoDB:
> ```json
> {
>   "switch_id": 1,
>   "name": "Gateron Yellow",
>   "compatible_kits": [101, 205, 308]
> }
> ```
>
> Như vậy đọc dữ liệu một document là ra hết thông tin tương thích, không cần JOIN. Cách này có ổn không, và có vấn đề gì không?

---

**Bước 3 — Thách thức về sự cần thiết của Java 8 Streams**

> **Tôi:**
>
> Tôi đã hiểu vì sao không nên dùng array trong MongoDB cho quan hệ tương thích — sẽ gây mất đồng bộ và query chậm. Tôi chấp nhận giữ MySQL với bảng junction.
>
> Nhưng tôi muốn tranh luận về phần thống kê doanh thu. AI đề xuất dùng Java 8 Streams với `Collectors.groupingBy()` để xử lý ở tầng Java. Tôi thấy không cần thiết — tôi có thể dùng `SELECT category, SUM(amount) FROM revenue_records GROUP BY category` thẳng trong SQL là xong. Database đã tối ưu sẵn GROUP BY rồi, xử lý ở tầng Java thêm complexity không?

---

**Bước 4 — Đề xuất tách Microservice cho phần shipping**

> **Tôi:**
>
> Phần tích hợp GHTK, AI đề xuất gọi API trực tiếp từ trong monolith Spring Boot qua `WebClient`. Tôi nghĩ đây là cơ hội tốt để áp dụng Microservice Architecture — tách riêng một service chuyên xử lý shipping và logistics. Điều này sẽ giúp:
> - Dễ scale độc lập khi số đơn hàng tăng
> - Dễ thay thế GHTK bằng đối tác khác sau này
> - Tách biệt concern rõ ràng hơn
>
> Tôi nên xây microservice shipping riêng không? Và nếu có thì cần giải quyết vấn đề giao tiếp giữa các service như thế nào?

---

### Tổng kết giải pháp công nghệ được chọn

| Layer | Công nghệ | Lý do chọn |
|-------|-----------|------------|
| Backend Framework | Spring Boot 3.x | Ecosystem đầy đủ, phù hợp enterprise |
| Database | MySQL 8 (InnoDB) | ACID, FK constraint, chuẩn hóa quan hệ n-n |
| ORM | Spring Data JPA + Hibernate 6 | Mapping n-n sạch với `@ManyToMany` |
| Phân quyền | Spring Security + JWT | Stateless, 3 role rõ ràng |
| Thống kê | Java 8 Streams API | `groupingBy`, `summingDouble` — không dùng for loop |
| Logistics API | GHTK REST API | Có endpoint hỏa tốc xe máy nội thành |
| HTTP Client | Spring WebClient | Non-blocking, phù hợp gọi external API |
| Cache | Redis 7 | Cache giá ship, inventory lookup |
| API Docs | Swagger / OpenAPI 3 | Tài liệu API tự động |

---

## 3.2 Phân Tích Thực Thể

> Danh sách đầy đủ 25 Entities được tổ chức trong file [`docs/entities.md`](docs/entities.md)

### Tóm tắt theo phân hệ

| Phân hệ | Số thực thể | Thực thể chính |
|---------|-------------|----------------|
| User & Role | 4 | `users`, `roles`, `user_roles`, `modder_profiles` |
| Inventory | 12 | `switch_products`, `keycap_sets`, `keyboard_kits` + 6 lookup + 3 junction n-n |
| Order & Revenue | 3 | `orders`, `order_items`, `revenue_records` |
| Modding | 2 | `modding_orders`, `modding_services` |
| Shipping | 4 | `shipping_requests`, `logistics_partners`, `shipping_rates`, `shipment_tracking_events` |
| **Tổng** | **25** | — |

### Bảng Junction chuẩn hóa n-n (không dùng array)

| Bảng Junction | Quan hệ | Mô tả |
|---------------|---------|-------|
| `switch_kit_compatibility` | `switch_products` **n-n** `keyboard_kits` | Switch nào tương thích với kit nào |
| `keycap_kit_compatibility` | `keycap_sets` **n-n** `keyboard_kits` | Keycap set nào phù hợp với kit nào |
| `switch_keycap_compatibility` | `switch_products` **n-n** `keycap_sets` | Stem switch có khớp profile keycap không |

---

## 3.3 Sơ Đồ Quan Hệ Thực Thể (ERD)

Các sơ đồ ERD được lưu trong thư mục [`docs/erd_diagram/`](docs/erd_diagram/) dưới định dạng Mermaid — render trực tiếp trên GitHub hoặc [Mermaid Live Editor](https://mermaid.live).

| File | Nội dung |
|------|----------|
| [`01_user_management_erd.md`](docs/erd_diagram/01_user_management_erd.md) | User, Role, UserRole (junction n-n), ModderProfile (1-1) |
| [`02_inventory_erd.md`](docs/erd_diagram/02_inventory_erd.md) | Switch, Keycap, Kit, 6 bảng lookup và 3 bảng junction tương thích n-n |
| [`03_order_revenue_erd.md`](docs/erd_diagram/03_order_revenue_erd.md) | Order, OrderItem, ModdingOrder, ModdingService, RevenueRecord |
| [`04_shipping_erd.md`](docs/erd_diagram/04_shipping_erd.md) | ShippingRequest, LogisticsPartner, ShippingRate, TrackingEvent + GHTK API |
| [`05_full_system_erd.md`](docs/erd_diagram/05_full_system_erd.md) | Toàn bộ 25 thực thể — sơ đồ tổng hợp |



