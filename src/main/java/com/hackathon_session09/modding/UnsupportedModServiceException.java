package com.hackathon_session09.modding;

/**
 * Exception được ném khi không tìm thấy handler nào hỗ trợ loại dịch vụ yêu cầu.
 *
 * Thay thế cho RuntimeException chung chung trong phiên bản cũ,
 * giúp caller phân biệt rõ ràng lỗi "dịch vụ chưa hỗ trợ".
 */
public class UnsupportedModServiceException extends RuntimeException {

    public UnsupportedModServiceException(String message) {
        super(message);
    }
}
