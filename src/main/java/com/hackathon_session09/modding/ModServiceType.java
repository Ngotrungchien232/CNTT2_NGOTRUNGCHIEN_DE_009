package com.hackathon_session09.modding;

/**
 * Enum định nghĩa các loại dịch vụ mod được hỗ trợ.
 *
 * Lợi ích so với String thô:
 *   ✅ Type-safe — compiler báo lỗi ngay nếu dùng sai giá trị
 *   ✅ Không thể typo — IDE tự gợi ý
 *   ✅ Dễ refactor — đổi tên ở một chỗ, áp dụng toàn bộ project
 *
 * Khi thêm dịch vụ mới, chỉ cần thêm một entry tại đây.
 */
public enum ModServiceType {
    LUBE_SWITCH,
    TAPE_MOD,
    CASE_FOAM,
    SOLDERING,
    WIRE_BALANCING
}
