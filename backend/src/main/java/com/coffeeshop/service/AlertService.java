package com.coffeeshop.service;

import com.coffeeshop.entity.Alert;
import com.coffeeshop.entity.Order;
import com.coffeeshop.repository.AlertRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertService {

    private final AlertRepository alertRepository;

    @Transactional
    public Alert createAlert(Order order, String alertType, String message) {

        List<Alert> existingAlerts = alertRepository.findByOrderIdAndAlertTypeAndResolvedFalse(
                order.getId(), alertType);

        if (!existingAlerts.isEmpty()) {
            return existingAlerts.get(0);
        }

        Alert alert = Alert.builder()
                .order(order)
                .alertType(alertType)
                .message(message)
                .createdAt(LocalDateTime.now())
                .resolved(false)
                .build();

        log.warn("ALERT CREATED: {} - {}", alertType, message);
        return alertRepository.save(alert);
    }

    public List<Alert> getUnresolvedAlerts() {
        return alertRepository.findByResolvedFalse();
    }

    @Transactional
    public void resolveAlert(Long alertId) {
        alertRepository.findById(alertId).ifPresent(alert -> {
            alert.setResolved(true);
            alert.setResolvedAt(LocalDateTime.now());
            alertRepository.save(alert);
            log.info("Alert #{} resolved", alertId);
        });
    }

    @Transactional
    public void autoResolveAlertsForOrder(Long orderId) {
        List<Alert> alerts = alertRepository.findByOrderIdAndResolvedFalse(orderId);
        for (Alert alert : alerts) {
            alert.setResolved(true);
            alert.setResolvedAt(LocalDateTime.now());
        }
        if (!alerts.isEmpty()) {
            alertRepository.saveAll(alerts);
            log.info("Auto-resolved {} alerts for Order #{}", alerts.size(), orderId);
        }
    }
}
