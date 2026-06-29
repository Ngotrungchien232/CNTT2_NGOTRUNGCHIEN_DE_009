package com.hackathon_session09.modding;

/**
 * Đại diện cho một dịch vụ mod trong đơn hàng.
 *
 * Thiết kế Immutable:
 *   - Không có setter → không ai có thể thay đổi dữ liệu sau khi tạo
 *   - Validation trong constructor → đảm bảo object luôn ở trạng thái hợp lệ
 *   - An toàn khi dùng đa luồng (thread-safe by design)
 */
public class ModService {

    private final ModServiceType type;
    private final int quantity;

    /**
     * @param type     loại dịch vụ mod (không được null)
     * @param quantity số lượng (phải >= 0)
     * @throws IllegalArgumentException nếu tham số không hợp lệ
     */
    public ModService(ModServiceType type, int quantity) {
        if (type == null) {
            throw new IllegalArgumentException("Loại dịch vụ không được null");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("Số lượng không được âm, nhận được: " + quantity);
        }
        this.type = type;
        this.quantity = quantity;
    }

    public ModServiceType getType() {
        return type;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    public String toString() {
        return "ModService{type=" + type + ", quantity=" + quantity + "}";
    }
}
