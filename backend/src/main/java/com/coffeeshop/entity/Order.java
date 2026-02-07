package com.coffeeshop.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private User customer;

    @ManyToOne
    @JoinColumn(name = "barista_id")
    private Barista assignedBarista;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @Builder.Default
    private List<OrderItem> items = new ArrayList<>();

    private int priorityScore;

    private int skippedCount; // For fairness tracking

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    @CreationTimestamp
    private LocalDateTime orderTime; // Arrival Time

    private LocalDateTime deadline; // Hard constraint (Arrival + 10 mins)

    private LocalDateTime completedTime;

    private boolean isEmergency; // If priority boosted due to wait

    // For metrics and stats
    private int totalPrepTime;

    private double totalPrice;

    public enum OrderStatus {
        PENDING, // In Queue
        ASSIGNED, // Assigned to Barista
        PREPARING, // Barista working on it
        COMPLETED,
        CANCELLED
    }
}
