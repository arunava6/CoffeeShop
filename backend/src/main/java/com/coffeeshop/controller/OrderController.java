package com.coffeeshop.controller;

import com.coffeeshop.dto.Dto;
import com.coffeeshop.entity.Order;
import com.coffeeshop.service.OrderService;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<Order> placeOrder(@RequestBody Dto.OrderRequest request, Authentication authentication) {
        String username = authentication.getName();
        return ResponseEntity.ok(orderService.createOrder(request, username));
    }

    @GetMapping
    public ResponseEntity<List<Order>> getMyOrders(Authentication authentication) {
        String username = authentication.getName();
        // Check if user is Admin/Barista to see all, or Customer to see only theirs
        boolean isStaff = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_BARISTA"));

        if (isStaff) {
            return ResponseEntity.ok(orderService.getAllOrders());
        } else {
            return ResponseEntity.ok(orderService.getOrdersByUsername(username));
        }
    }

    @GetMapping("/active")
    public ResponseEntity<List<Order>> getActiveOrders() {
        return ResponseEntity.ok(orderService.getActiveOrders());
    }

    @GetMapping("/queue")
    public ResponseEntity<QueueStatusResponse> getQueueStatus() {
        List<Order> activeOrders = orderService.getActiveOrders();
        return ResponseEntity.ok(QueueStatusResponse.builder()
                .queue(activeOrders)
                .queueLength(activeOrders.size())
                .build());
    }

    @GetMapping("/{id}/status")
    public ResponseEntity<OrderDetailResponse> getOrderStatus(@PathVariable Long id, Authentication authentication) {
        Order order = orderService.getAllOrders().stream()
                .filter(o -> o.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // Check authorization: customer can only see their own orders, staff can see
        // all
        boolean isStaff = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_BARISTA"));
        if (!isStaff && !order.getCustomer().getUsername().equals(authentication.getName())) {
            return ResponseEntity.status(403).build();
        }

        // Calculate wait time
        long waitTime = 0;
        if (order.getOrderTime() != null) {
            if (order.getStatus() == Order.OrderStatus.COMPLETED && order.getCompletedTime() != null) {
                waitTime = java.time.Duration.between(order.getOrderTime(), order.getCompletedTime()).toMinutes();
            } else {
                waitTime = java.time.Duration.between(order.getOrderTime(), java.time.LocalDateTime.now()).toMinutes();
            }
        }

        // Calculate queue position
        List<Order> pendingOrders = orderService.getActiveOrders();
        int position = 0;
        for (int i = 0; i < pendingOrders.size(); i++) {
            if (pendingOrders.get(i).getId().equals(id)) {
                position = i + 1;
                break;
            }
        }

        return ResponseEntity.ok(OrderDetailResponse.builder()
                .order(order)
                .waitTimeMinutes(waitTime)
                .queuePosition(position)
                .estimatedCompletionMinutes(order.getTotalPrepTime() + (int) waitTime)
                .build());
    }

    @Data
    @Builder
    public static class QueueStatusResponse {
        private List<Order> queue;
        private int queueLength;
    }

    @Data
    @Builder
    public static class OrderDetailResponse {
        private Order order;
        private long waitTimeMinutes;
        private int queuePosition;
        private int estimatedCompletionMinutes;
    }
}
