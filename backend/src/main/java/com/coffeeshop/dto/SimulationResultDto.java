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
public class SimulationResultDto {
    private List<TestCaseResultDto> testCases;
    private List<CustomerSatisfactionDto> allCustomerFeedback;
    private int totalSimulatedOrders;
    private double overallAvgWaitTime;
    private double overallSatisfactionRate;
    private String mostEfficientBarista;
    private List<BaristaPerformanceDto> aggregatedBaristaPerformance;
}
