package com.coffeeshop.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BaristaPerformanceDto {
    private Long baristaId;
    private String baristaName;
    private int totalOrdersCompleted;
    private int totalPrepTimeMinutes;
    private double avgOrdersPerHour;
    private double workloadPercentage;
    private String currentStatus; // IDLE or BUSY
}
