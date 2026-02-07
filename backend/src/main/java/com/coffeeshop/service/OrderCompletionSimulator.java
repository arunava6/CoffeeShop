package com.coffeeshop.service;

import com.coffeeshop.entity.Barista;
import com.coffeeshop.entity.Order;
import com.coffeeshop.repository.BaristaRepository;
import com.coffeeshop.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderCompletionSimulator {

    private final OrderRepository orderRepository;
    private final BaristaRepository baristaRepository;
    private final AlertService alertService;

    @Scheduled(fixedRate = 30000) // Every 30 seconds
    @Transactional
    public void checkAndCompleteOrders() {
        List<Order> preparingOrders = orderRepository.findByStatus(Order.OrderStatus.PREPARING);

        for (Order order : preparingOrders) {
            if (isOrderReady(order)) {
                completeOrder(order);
            }
        }
    }

    private boolean isOrderReady(Order order) {
        if (order.getOrderTime() == null) {
            return false;
        }

        long elapsedMinutes = Duration.between(order.getOrderTime(), LocalDateTime.now()).toMinutes();

        return elapsedMinutes >= order.getTotalPrepTime();
    }

    @Transactional
    public void completeOrder(Order order) {
        log.info("Completing Order #{} (Customer: {})", order.getId(), order.getCustomer().getUsername());

        order.setStatus(Order.OrderStatus.COMPLETED);
        order.setCompletedTime(LocalDateTime.now());

        Barista barista = order.getAssignedBarista();
        if (barista != null) {
            // Decrease workload
            barista.setTotalPrepTimeMinutes(
                    Math.max(0, barista.getTotalPrepTimeMinutes() - order.getTotalPrepTime()));
            barista.setCurrentOrdersCount(
                    Math.max(0, barista.getCurrentOrdersCount() - 1));

            if (barista.getCurrentOrdersCount() == 0) {
                barista.setStatus(Barista.BaristaStatus.IDLE);
                log.info("Barista {} is now IDLE", barista.getName());
            }

            baristaRepository.save(barista);
        }

        alertService.autoResolveAlertsForOrder(order.getId());

        orderRepository.save(order);
    }
}
