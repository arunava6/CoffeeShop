package com.coffeeshop.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "baristas")
public class Barista {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private BaristaStatus status;

    // Workload tracking
    private int currentOrdersCount;
    private int totalPrepTimeMinutes; // Sum of prep time of assigned orders

    public enum BaristaStatus {
        IDLE,
        BUSY
    }
}
