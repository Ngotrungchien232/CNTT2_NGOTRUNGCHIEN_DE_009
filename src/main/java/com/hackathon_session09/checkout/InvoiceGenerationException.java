package com.hackathon_session09.checkout;

/**
 * =====================================================================
 *  CUSTOM EXCEPTION – InvoiceGenerationException
 * =====================================================================
 *
 *  MỤC ĐÍCH:
 *  Đây là một Unchecked Exception (kế thừa RuntimeException).
 *  Nó được thiết kế để bọc (wrap) IOException hoặc bất kỳ lỗi I/O
 *  nào xảy ra trong quá trình sinh file hóa đơn PDF.
 *
 *  LÝ DO DÙNG RuntimeException THAY VÌ IOException:
 *  Spring @Transactional mặc định CHỈ rollback khi gặp
 *  Unchecked Exception (RuntimeException hoặc Error).
 *  Nếu để IOException (Checked Exception) lan ra, Spring sẽ
 *  COMMIT giao dịch, gây ra tình trạng mất toàn vẹn dữ liệu.
 *
 *  Bằng cách wrap IOException vào RuntimeException này,
 *  Spring sẽ tự động rollback giao dịch.
 *
 *  ─── Phân loại Exception trong Java ─────────────────────────────────
 *
 *  Throwable
 *  ├── Error              (Unchecked – JVM crash, OutOfMemoryError, ...)
 *  └── Exception
 *      ├── RuntimeException   ← UNCHECKED (không bắt buộc try-catch / throws)
 *      │   ├── NullPointerException
 *      │   ├── IllegalArgumentException
 *      │   └── InvoiceGenerationException  ← Class này
 *      └── IOException        ← CHECKED (bắt buộc khai báo throws hoặc try-catch)
 *          ├── FileNotFoundException
 *          └── ...
 *
 * =====================================================================
 */
public class InvoiceGenerationException extends RuntimeException {

    /**
     * @param message Thông điệp mô tả lỗi
     * @param cause   Exception gốc gây ra lỗi (thường là IOException)
     */
    public InvoiceGenerationException(String message, Throwable cause) {
        super(message, cause);
    }
}
