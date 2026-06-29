package com.hackathon_session09.modding;

/**
 * ============================================================
 *  STRATEGY PATTERN — ModServiceHandler (Strategy Interface)
 * ============================================================
 *
 * Contract mà mỗi dịch vụ mod phải tuân thủ.
 *
 * Cải tiến so với phiên bản trước:
 *   - getSupportedType() trả về enum thay vì String thô → type-safe
 *   - getDescription() tách riêng → handler không còn vi phạm SRP
 *     bằng cách vừa in log vừa tính tiền trong cùng một method
 */
public interface ModServiceHandler {

    /**
     * Trả về loại dịch vụ mà handler này chịu trách nhiệm xử lý.
     * Dùng enum thay vì String để đảm bảo type-safe.
     *
     * @return {@link ModServiceType} tương ứng
     */
    ModServiceType getSupportedType();

    /**
     * Mô tả ngắn về thao tác thực hiện (dùng cho logging).
     * Tách khỏi calculateCost() để tuân thủ SRP.
     *
     * @return chuỗi mô tả (vd: "Đang apply mỡ bôi trơn Krytox 205g0...")
     */
    String getDescription();

    /**
     * Tính chi phí cho dịch vụ này.
     * CHỈ tính toán, KHÔNG in log — SRP được đảm bảo.
     *
     * @param mod thông tin dịch vụ (loại, số lượng)
     * @return chi phí (đơn vị: VNĐ)
     */
    double calculateCost(ModService mod);
}
