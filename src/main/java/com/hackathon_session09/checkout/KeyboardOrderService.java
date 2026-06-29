package com.hackathon_session09.checkout;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;

/**
 * =====================================================================
 *  KeyboardOrderService – PHIÊN BẢN ĐÃ SỬA LỖI
 * =====================================================================
 *
 *  VẤN ĐỀ GỐC RỄ (Root Cause):
 *  ─────────────────────────────────────────────────────────────────────
 *  @Transactional của Spring AOP sử dụng cơ chế interceptor (proxy).
 *  Theo thiết kế mặc định của Spring (và chuẩn EJB lịch sử):
 *
 *    ✅ ROLLBACK tự động khi:  RuntimeException (Unchecked) hoặc Error
 *    ❌ COMMIT vẫn xảy ra khi: Checked Exception (vd: IOException)
 *
 *  Lý do lịch sử: Triết lý thiết kế ban đầu cho rằng Checked Exception
 *  là "lỗi có thể hồi phục được" (recoverable business error) – ví dụ
 *  "không tìm thấy sản phẩm" – nên KHÔNG nên rollback transaction.
 *  Còn RuntimeException là "lỗi không mong đợi" (unexpected bug) –
 *  nên rollback để giữ toàn vẹn dữ liệu.
 *
 *  Tuy nhiên trong thực tế, IOException khi ghi file là lỗi NGHIÊM TRỌNG
 *  và chúng ta BẮT BUỘC phải rollback để tránh mất đồng bộ:
 *  (DB có record nhưng file PDF không tồn tại).
 *
 *  GIẢI PHÁP (2 cách):
 *  ─────────────────────────────────────────────────────────────────────
 *  Cách 1 (KHUYẾN NGHỊ): Wrap IOException → InvoiceGenerationException
 *                         (một RuntimeException tùy chỉnh)
 *
 *  Cách 2 (Thay thế):    Dùng @Transactional(rollbackFor = IOException.class)
 *                         để chỉ định rõ ràng Spring phải rollback khi có
 *                         IOException. Xem phương thức placeOrderAlternative().
 *
 * =====================================================================
 */
@Service
public class KeyboardOrderService {

    private final OrderRepository orderRepository;

    public KeyboardOrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    // =================================================================
    //  CÁCH 1 (KHUYẾN NGHỊ): Wrap sang RuntimeException
    //  @Transactional không cần tham số rollbackFor vì
    //  InvoiceGenerationException đã là RuntimeException → tự động rollback.
    // =================================================================
    @Transactional
    public OrderConfirmation placeOrder(OrderRequest request) {
        System.out.println("Bắt đầu xử lý đơn hàng phím cơ cho user: " + request.getUserId());

        // Bước 1: Lưu đơn hàng vào Database MySQL
        Order newOrder = new Order(request.getUserId(), request.getTotalAmount(), "PENDING");
        orderRepository.save(newOrder);
        System.out.println("✅ [DB] Đã lưu đơn hàng ID=" + newOrder.getId() + " vào database.");

        // Bước 2: Sinh file hóa đơn PDF và lưu xuống ổ đĩa
        // Nếu ném InvoiceGenerationException (RuntimeException) →
        //   Spring AOP interceptor bắt được → tự động ROLLBACK giao dịch.
        generateInvoicePdf(newOrder);

        System.out.println("✅ [PDF] File hóa đơn đã được tạo thành công.");
        return new OrderConfirmation(newOrder.getId(), "SUCCESS");
    }

    // =================================================================
    //  CÁCH 2 (Thay thế): Dùng rollbackFor để chỉ định tường minh
    //  @Transactional(rollbackFor = IOException.class) bắt buộc Spring
    //  phải rollback ngay cả khi nhận được một Checked Exception (IOException).
    //  Phương thức này phải khai báo "throws IOException".
    // =================================================================
    @Transactional(rollbackFor = IOException.class)
    public OrderConfirmation placeOrderAlternative(OrderRequest request) throws IOException {
        System.out.println("Bắt đầu xử lý đơn hàng (cách 2) cho user: " + request.getUserId());

        Order newOrder = new Order(request.getUserId(), request.getTotalAmount(), "PENDING");
        orderRepository.save(newOrder);
        System.out.println("✅ [DB] Đã lưu đơn hàng ID=" + newOrder.getId() + " vào database.");

        // IOException lan ra trực tiếp – Spring sẽ rollback vì có rollbackFor
        generateInvoicePdfChecked(newOrder);

        System.out.println("✅ [PDF] File hóa đơn đã được tạo thành công.");
        return new OrderConfirmation(newOrder.getId(), "SUCCESS");
    }

    // ─── Phương thức nội bộ (private helper) ────────────────────────────────

    /**
     * [CÁCH 1] Giả lập sinh PDF – ném RuntimeException (InvoiceGenerationException)
     * để Spring proxy có thể bắt và rollback giao dịch.
     *
     * @throws InvoiceGenerationException nếu không thể ghi file PDF
     */
    private void generateInvoicePdf(Order order) {
        try {
            // Giả lập lỗi I/O khi ghi file PDF xuống ổ cứng
            throw new IOException("Không thể ghi file hóa đơn PDF vào hệ thống lưu trữ");
        } catch (IOException e) {
            // ⚠️  QUAN TRỌNG: Wrap IOException sang InvoiceGenerationException
            // InvoiceGenerationException extends RuntimeException
            // → Spring @Transactional sẽ ROLLBACK khi bắt được ngoại lệ này.
            throw new InvoiceGenerationException(
                    "Lỗi sinh hóa đơn PDF cho đơn hàng ID=" + order.getId(), e);
        }
    }

    /**
     * [CÁCH 2] Giả lập sinh PDF – ném trực tiếp IOException (Checked Exception).
     * Chỉ hoạt động đúng khi phương thức gọi nó có @Transactional(rollbackFor = IOException.class).
     *
     * @throws IOException nếu không thể ghi file PDF
     */
    private void generateInvoicePdfChecked(Order order) throws IOException {
        throw new IOException("Không thể ghi file hóa đơn PDF vào hệ thống lưu trữ");
    }
}
