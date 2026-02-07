package com.coffeeshop.controller;

import com.coffeeshop.dto.BaristaPerformanceDto;
import com.coffeeshop.dto.SimulationResultDto;
import com.coffeeshop.entity.Alert;
import com.coffeeshop.entity.Barista;
import com.coffeeshop.entity.Order;
import com.coffeeshop.repository.BaristaRepository;
import com.coffeeshop.service.AlertService;
import com.coffeeshop.service.OrderService;
import com.coffeeshop.service.SimulationService;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final BaristaRepository baristaRepository;
    private final OrderService orderService;
    private final AlertService alertService;
    private final SimulationService simulationService;

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardStats> getDashboardStats() {
        List<Barista> baristas = baristaRepository.findAll();
        List<Order> activeOrders = orderService.getActiveOrders();

        long pendingCount = activeOrders.size();
        // Determine avg wait time of pending orders
        double avgWait = activeOrders.stream()
                .mapToLong(o -> java.time.Duration.between(o.getOrderTime(), java.time.LocalDateTime.now()).toMinutes())
                .average().orElse(0.0);

        return ResponseEntity.ok(DashboardStats.builder()
                .baristas(baristas)
                .queue(activeOrders)
                .pendingCount(pendingCount)
                .avgWaitTimeMinutes(avgWait)
                .build());
    }

    @GetMapping("/baristas")
    public ResponseEntity<List<Barista>> getAllBaristas() {
        return ResponseEntity.ok(baristaRepository.findAll());
    }

    @PostMapping("/baristas")
    public ResponseEntity<Barista> addBarista(@RequestBody Barista barista) {
        barista.setStatus(Barista.BaristaStatus.IDLE);
        barista.setCurrentOrdersCount(0);
        barista.setTotalPrepTimeMinutes(0);
        return ResponseEntity.ok(baristaRepository.save(barista));
    }

    @GetMapping("/alerts")
    public ResponseEntity<List<Alert>> getAlerts() {
        return ResponseEntity.ok(alertService.getUnresolvedAlerts());
    }

    @PostMapping("/alerts/{id}/resolve")
    public ResponseEntity<Void> resolveAlert(@PathVariable Long id) {
        alertService.resolveAlert(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/metrics")
    public ResponseEntity<MetricsResponse> getMetrics() {
        List<Order> allOrders = orderService.getAllOrders();
        List<Order> completedOrders = allOrders.stream()
                .filter(o -> o.getStatus() == Order.OrderStatus.COMPLETED)
                .toList();
        List<Order> timeoutOrders = completedOrders.stream()
                .filter(o -> {
                    if (o.getOrderTime() == null || o.getCompletedTime() == null)
                        return false;
                    long waitTime = java.time.Duration.between(o.getOrderTime(), o.getCompletedTime()).toMinutes();
                    return waitTime > 10;
                })
                .toList();

        // Average wait time
        double avgWaitTime = completedOrders.stream()
                .mapToLong(o -> java.time.Duration.between(o.getOrderTime(), o.getCompletedTime()).toMinutes())
                .average()
                .orElse(0.0);

        // Timeout rate
        double timeoutRate = completedOrders.isEmpty() ? 0.0 : (timeoutOrders.size() * 100.0) / completedOrders.size();

        // Workload balance
        List<Barista> baristas = baristaRepository.findAll();
        double totalLoad = baristas.stream().mapToInt(Barista::getTotalPrepTimeMinutes).sum();
        double avgLoad = baristas.isEmpty() ? 0 : totalLoad / baristas.size();

        // Calculate standard deviation
        double variance = baristas.stream()
                .mapToDouble(b -> Math.pow(b.getTotalPrepTimeMinutes() - avgLoad, 2))
                .average()
                .orElse(0.0);
        double stdDev = Math.sqrt(variance);
        double workloadBalance = avgLoad == 0 ? 100.0 : 100.0 - (stdDev / avgLoad * 100.0);

        return ResponseEntity.ok(MetricsResponse.builder()
                .totalOrders(allOrders.size())
                .completedOrders(completedOrders.size())
                .avgWaitTimeMinutes(avgWaitTime)
                .timeoutRate(timeoutRate)
                .workloadBalance(workloadBalance)
                .build());
    }

    /**
     * Get barista performance metrics from real database orders
     */
    @GetMapping("/metrics/baristas")
    public ResponseEntity<List<BaristaPerformanceDto>> getBaristaPerformance() {
        List<Barista> baristas = baristaRepository.findAll();
        List<Order> completedOrders = orderService.getAllOrders().stream()
                .filter(o -> o.getStatus() == Order.OrderStatus.COMPLETED)
                .toList();

        int totalOrders = completedOrders.size();
        List<BaristaPerformanceDto> performances = new ArrayList<>();

        for (Barista barista : baristas) {
            // Count orders for this barista
            List<Order> baristaOrders = completedOrders.stream()
                    .filter(o -> o.getAssignedBarista() != null
                            && o.getAssignedBarista().getId().equals(barista.getId()))
                    .toList();

            int ordersCompleted = baristaOrders.size();
            int totalPrepTime = barista.getTotalPrepTimeMinutes();
            double avgOrdersPerHour = totalPrepTime > 0 ? (ordersCompleted * 60.0) / totalPrepTime : 0;
            double workloadPercentage = totalOrders > 0 ? (ordersCompleted * 100.0) / totalOrders : 0;

            performances.add(BaristaPerformanceDto.builder()
                    .baristaId(barista.getId())
                    .baristaName(barista.getName())
                    .totalOrdersCompleted(ordersCompleted)
                    .totalPrepTimeMinutes(totalPrepTime)
                    .avgOrdersPerHour(avgOrdersPerHour)
                    .workloadPercentage(workloadPercentage)
                    .currentStatus(barista.getStatus().name())
                    .build());
        }

        return ResponseEntity.ok(performances);
    }

    /**
     * Run simulation with specified number of test cases (default 10)
     * All data is generated in-memory and not persisted
     */
    @PostMapping("/simulation/run")
    public ResponseEntity<SimulationResultDto> runSimulation(@RequestParam(defaultValue = "10") int testCases) {
        if (testCases < 1 || testCases > 50) {
            throw new IllegalArgumentException("Test cases must be between 1 and 50");
        }

        SimulationResultDto result = simulationService.runSimulation(testCases);
        return ResponseEntity.ok(result);
    }

    @Data
    @Builder
    public static class DashboardStats {
        private List<Barista> baristas;
        private List<Order> queue;
        private long pendingCount;
        private double avgWaitTimeMinutes;
    }

    @Data
    @Builder
    public static class MetricsResponse {
        private long totalOrders;
        private long completedOrders;
        private double avgWaitTimeMinutes;
        private double timeoutRate;
        private double workloadBalance;
    }
}
