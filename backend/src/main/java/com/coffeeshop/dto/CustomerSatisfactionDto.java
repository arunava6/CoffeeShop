package com.coffeeshop.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomerSatisfactionDto {
    private Long orderId;
    private String customerUsername;
    private LocalDateTime orderTime;
    private LocalDateTime completedTime;
    private long waitingTimeMinutes;
    private String feedback; // "Satisfied" or "Complaint"
    private String drinksSummary;
}
