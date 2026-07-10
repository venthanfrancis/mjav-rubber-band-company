package com.mjav.rubberband.repository;

import com.mjav.rubberband.entity.CustomerOrder;
import com.mjav.rubberband.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {

    long countByStatus(OrderStatus status);

    List<CustomerOrder> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
}
