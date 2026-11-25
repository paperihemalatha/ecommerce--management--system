package com.ecommerce.ecommerce_management_system.repository;

import com.ecommerce.ecommerce_management_system.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import com.ecommerce.ecommerce_management_system.entity.Order;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByCustomerName(String customerName);
}

