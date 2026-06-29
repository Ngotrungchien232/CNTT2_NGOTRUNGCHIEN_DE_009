package com.hackathon_session09.modding;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * ============================================================
 *  STRATEGY PATTERN — ModServiceHandlerRegistry (Context)
 * ============================================================
 *
 * Registry tự động thu thập TẤT CẢ các bean implement
 * {@link ModServiceHandler} trong Spring context, rồi lập chỉ mục
 * theo {@link ModServiceType} để tra cứu O(1).
 *
 * Cải tiến so với phiên bản trước:
 *   - Key là enum {@link ModServiceType} thay vì String → type-safe
 *   - Không còn cần gọi .toUpperCase() → loại bỏ rủi ro string manipulation
 */
@Component
public class ModServiceHandlerRegistry {

    /** Map<ModServiceType, Handler> — được xây dựng một lần lúc Spring khởi động */
    private final Map<ModServiceType, ModServiceHandler> handlerMap;

    /**
     * Spring tự động inject danh sách tất cả bean {@link ModServiceHandler}.
     *
     * @param handlers danh sách handler do Spring quản lý
     */
    public ModServiceHandlerRegistry(List<ModServiceHandler> handlers) {
        this.handlerMap = handlers.stream()
                .collect(Collectors.toMap(
                        ModServiceHandler::getSupportedType,
                        Function.identity()
                ));
    }

    /**
     * Tìm handler phù hợp theo loại dịch vụ.
     *
     * @param type loại dịch vụ (enum, không thể sai)
     * @return handler tương ứng
     * @throws UnsupportedModServiceException nếu không có handler nào hỗ trợ loại này
     */
    public ModServiceHandler resolve(ModServiceType type) {
        ModServiceHandler handler = handlerMap.get(type);
        if (handler == null) {
            throw new UnsupportedModServiceException(
                    "Dịch vụ mod [" + type + "] chưa được xưởng hỗ trợ. "
                    + "Để thêm dịch vụ này, hãy tạo một class mới implement ModServiceHandler."
            );
        }
        return handler;
    }
}
