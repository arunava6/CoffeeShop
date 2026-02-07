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
public class EnhancedBaristaScheduler {

    private final OrderRepository orderRepository;
    private final BaristaRepository baristaRepository;
    private final PriorityScoringService priorityScoringService;
    private final AlertService alertService;

    @Scheduled(fixedRate = 30000) // Every 30 seconds
    @Transactional
    public void scheduleOrders() {
        log.info("=== Running Priority Update and Order Assignment ===");

        updatePriorities();

        assignOrdersToBaristas();
    }

    @Transactional
    public void updatePriorities() {
        List<Order> pendingOrders = orderRepository.findByStatus(Order.OrderStatus.PENDING);
        LocalDateTime now = LocalDateTime.now();

        for (Order order : pendingOrders) {
            int newScore = priorityScoringService.calculatePriorityScore(order);
            order.setPriorityScore(newScore);

            long waitTimeMinutes = Duration.between(order.getOrderTime(), now).toMinutes();
            if (waitTimeMinutes >= 9) {
                alertService.createAlert(order, "TIMEOUT_RISK",
                        String.format("Order #%d approaching timeout! Wait: %d minutes",
                                order.getId(), waitTimeMinutes));
            } else if (waitTimeMinutes >= 8) {
                alertService.createAlert(order, "EMERGENCY_WAIT",
                        String.format("Order #%d emergency status! Wait: %d minutes",
                                order.getId(), waitTimeMinutes));
            }
        }

        orderRepository.saveAll(pendingOrders);
        log.info("Updated priorities for {} pending orders", pendingOrders.size());
    }

    @Transactional
    public void assignOrdersToBaristas() {
        List<Order> pendingOrders = orderRepository.findByStatus(Order.OrderStatus.PENDING);

        if (pendingOrders.isEmpty()) {
            log.info("No pending orders to assign");
            return;
        }

        pendingOrders.sort((o1, o2) -> Integer.compare(o2.getPriorityScore(), o1.getPriorityScore()));

        List<Barista> baristas = baristaRepository.findAll();

        double totalLoad = baristas.stream().mapToInt(Barista::getTotalPrepTimeMinutes).sum();
        double avgLoad = baristas.isEmpty() ? 0 : totalLoad / baristas.size();

        log.info("Average barista workload: {} minutes", avgLoad);

        for (Barista barista : baristas) {
            if (barista.getStatus() == Barista.BaristaStatus.IDLE) {
                Order orderToAssign = findBestOrderForBarista(barista, pendingOrders, avgLoad);

                if (orderToAssign != null) {
                    assignOrder(barista, orderToAssign);
                    pendingOrders.remove(orderToAssign);

                    trackFairness(orderToAssign, pendingOrders);
                }
            }
        }
    }


    private Order findBestOrderForBarista(Barista barista, List<Order> pendingOrders, double avgLoad) {
        if (pendingOrders.isEmpty()) {
            return null;
        }

        double loadRatio = avgLoad == 0 ? 1.0 : (double) barista.getTotalPrepTimeMinutes() / avgLoad;
        boolean isOverloaded = loadRatio > 1.2;
        boolean isUnderutilized = loadRatio < 0.8;

        log.debug("Barista {} - Load ratio: {}, Overloaded: {}, Underutilized: {}",
                barista.getName(), loadRatio, isOverloaded, isUnderutilized);

        for (Order order : pendingOrders) {
            if (order.isEmergency()) {
                log.warn("EMERGENCY ASSIGNMENT: Order #{} (wait: {} min) to Barista {}",
                        order.getId(),
                        Duration.between(order.getOrderTime(), LocalDateTime.now()).toMinutes(),
                        barista.getName());
                return order;
            }
        }

        for (Order order : pendingOrders) {
            if (order.getSkippedCount() >= 3) {
                log.info("FAIRNESS ENFORCEMENT: Order #{} (skipped {} times) assigned to Barista {}",
                        order.getId(), order.getSkippedCount(), barista.getName());
                return order;
            }
        }

        Order selectedOrder = null;

        if (isOverloaded) {
            for (Order order : pendingOrders) {
                if (order.getTotalPrepTime() < 3) {
                    log.info("OVERLOADED ASSIGNMENT: Quick order #{} ({} min) to overloaded Barista {}",
                            order.getId(), order.getTotalPrepTime(), barista.getName());
                    selectedOrder = order;
                    break;
                }
            }

            if (selectedOrder == null && !pendingOrders.isEmpty()) {
                selectedOrder = pendingOrders.get(0);
            }
        } else if (isUnderutilized) {

            log.info("UNDERUTILIZED ASSIGNMENT: Giving complex order to Barista {}", barista.getName());
            selectedOrder = pendingOrders.get(0); // Highest priority
        } else {
            selectedOrder = pendingOrders.get(0);
        }

        return selectedOrder;
    }

    private void assignOrder(Barista barista, Order order) {
        log.info("Assigning Order #{} (Priority: {}, Prep: {} min) to Barista {}",
                order.getId(), order.getPriorityScore(), order.getTotalPrepTime(), barista.getName());

        order.setAssignedBarista(barista);
        order.setStatus(Order.OrderStatus.PREPARING); // Start preparing immediately

        barista.setStatus(Barista.BaristaStatus.BUSY);
        barista.setTotalPrepTimeMinutes(barista.getTotalPrepTimeMinutes() + order.getTotalPrepTime());
        barista.setCurrentOrdersCount(barista.getCurrentOrdersCount() + 1);

        baristaRepository.save(barista);
        orderRepository.save(order);
    }

    private void trackFairness(Order assignedOrder, List<Order> remainingOrders) {
        LocalDateTime assignedOrderTime = assignedOrder.getOrderTime();

        for (Order order : remainingOrders) {
            if (order.getOrderTime().isBefore(assignedOrderTime)) {
                order.setSkippedCount(order.getSkippedCount() + 1);

                if (order.getSkippedCount() >= 3) {
                    log.warn("Order #{} has been skipped {} times! Will prioritize next.",
                            order.getId(), order.getSkippedCount());
                }
            }
        }

        orderRepository.saveAll(remainingOrders);
    }
}
