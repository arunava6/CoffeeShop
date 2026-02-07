package com.coffeeshop.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TestCaseResultDto {
    private int testCaseNumber;
    private int totalOrders;
    private double avgWaitingTime;
    private double satisfactionRate;
    private double complaintRate;
    private int satisfiedCustomers;
    private int complainingCustomers;
    private List<BaristaPerformanceDto> baristaPerformances;
    private String status;
}
