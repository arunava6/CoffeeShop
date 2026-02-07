package com.coffeeshop.repository;

import com.coffeeshop.entity.Alert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertRepository extends JpaRepository<Alert, Long> {

    List<Alert> findByResolvedFalse();

    List<Alert> findByOrderIdAndResolvedFalse(Long orderId);

    List<Alert> findByOrderIdAndAlertTypeAndResolvedFalse(Long orderId, String alertType);
}
