package com.hackathon_session09.checkout;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository JPA cho entity Order.
 * Spring Data JPA tự động cung cấp toàn bộ các thao tác CRUD.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    // Không cần khai báo thêm – Spring Data JPA tự sinh implementation
}
