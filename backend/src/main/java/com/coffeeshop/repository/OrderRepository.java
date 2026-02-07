package com.coffeeshop.repository;

import com.coffeeshop.entity.Order;
import com.coffeeshop.entity.Order.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByStatus(OrderStatus status);

    // Find active orders (PENDING or ASSIGNED or PREPARING)
    @Query("SELECT o FROM Order o WHERE o.status IN ('PENDING', 'ASSIGNED', 'PREPARING') ORDER BY o.priorityScore DESC")
    List<Order> findActiveOrdersSortedByPriority();

    List<Order> findByCustomerUsername(String username);
}
