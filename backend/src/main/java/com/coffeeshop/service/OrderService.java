package com.coffeeshop.service;

import com.coffeeshop.dto.Dto;
import com.coffeeshop.entity.*;
import com.coffeeshop.repository.OrderRepository;
import com.coffeeshop.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final com.coffeeshop.repository.DrinkTypeRepository drinkTypeRepository;

    @Transactional
    public Order createOrder(Dto.OrderRequest request, String username) {
        User customer = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Order order = new Order();
        order.setCustomer(customer);
        order.setStatus(Order.OrderStatus.PENDING);
        order.setPriorityScore(0); // Initial score
        order.setCompletedTime(null);
        order.setEmergency(false);

        List<OrderItem> items = request.getItems().stream().map(itemDto -> {
            DrinkType drinkType = drinkTypeRepository.findByName(itemDto.getDrinkType())
                    .orElseThrow(() -> new RuntimeException("Drink type not found: " + itemDto.getDrinkType()));

            OrderItem item = new OrderItem();
            item.setDrinkType(drinkType);
            item.setQuantity(itemDto.getQuantity());
            item.setPrice(drinkType.getPrice()); // Set persisted price
            item.setOrder(order);
            return item;
        }).collect(Collectors.toList());

        order.setItems(items);

        // Calculate total prep time and price
        int totalPrep = 0;
        double totalPrice = 0.0;

        for (OrderItem item : items) {
            totalPrep += item.getDrinkType().getPrepTimeMinutes() * item.getQuantity();
            totalPrice += item.getDrinkType().getPrice() * item.getQuantity();
        }

        order.setTotalPrepTime(totalPrep);
        order.setTotalPrice(totalPrice);

        order.setDeadline(LocalDateTime.now().plusMinutes(10));

        return orderRepository.save(order);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public List<Order> getActiveOrders() {
        return orderRepository.findActiveOrdersSortedByPriority();
    }

    public List<Order> getOrdersByUsername(String username) {
        return orderRepository.findByCustomerUsername(username);
    }
}
