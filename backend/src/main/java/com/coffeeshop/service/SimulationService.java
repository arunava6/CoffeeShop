package com.coffeeshop.service;

import com.coffeeshop.dto.BaristaPerformanceDto;
import com.coffeeshop.dto.CustomerSatisfactionDto;
import com.coffeeshop.dto.SimulationResultDto;
import com.coffeeshop.dto.TestCaseResultDto;
import com.coffeeshop.entity.Barista;
import com.coffeeshop.entity.DrinkType;
import com.coffeeshop.entity.Order;
import com.coffeeshop.entity.OrderItem;
import com.coffeeshop.repository.BaristaRepository;
import com.coffeeshop.repository.DrinkTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class SimulationService {

    private final BaristaRepository baristaRepository;
    private final DrinkTypeRepository drinkTypeRepository;

    private static final int COMPLAINT_THRESHOLD_MINUTES = 8;
    private static final Random random = new Random();

    public SimulationResultDto runSimulation(int testCaseCount) {

        // Limit test cases between 1–10
        testCaseCount = Math.max(1, Math.min(testCaseCount, 10));

        List<TestCaseResultDto> testCaseResults = new ArrayList<>();
        List<CustomerSatisfactionDto> allCustomerFeedback = new ArrayList<>();
        List<BaristaPerformanceDto> aggregatedBaristaPerformance = new ArrayList<>();

        int totalOrders = 0;
        double totalWaitTime = 0;
        int totalSatisfied = 0;

        List<Barista> baristas = baristaRepository.findAll();
        if (baristas.isEmpty())
            throw new RuntimeException("No baristas available");

        List<DrinkType> drinkTypes = drinkTypeRepository.findAll();
        if (drinkTypes.isEmpty())
            throw new RuntimeException("No drink types available");

        Map<Long, BaristaStats> baristaStatsMap = new HashMap<>();
        for (Barista b : baristas)
            baristaStatsMap.put(b.getId(),
                    new BaristaStats(b.getId(), b.getName()));

        for (int i = 1; i <= testCaseCount; i++) {
            TestCaseResultDto result =
                    generateTestCase(i, baristas, drinkTypes, baristaStatsMap);

            testCaseResults.add(result);

            totalOrders += result.getTotalOrders();
            totalWaitTime += result.getAvgWaitingTime()
                    * result.getTotalOrders();
            totalSatisfied += result.getSatisfiedCustomers();
        }

        for (BaristaStats stats : baristaStatsMap.values())
            aggregatedBaristaPerformance.add(stats.toDto(totalOrders));

        String mostEfficientBarista =
                aggregatedBaristaPerformance.stream()
                        .max(Comparator.comparingDouble(
                                BaristaPerformanceDto::getAvgOrdersPerHour))
                        .map(BaristaPerformanceDto::getBaristaName)
                        .orElse("N/A");

        double avgWait =
                totalOrders > 0 ? totalWaitTime / totalOrders : 0;

        double satisfaction =
                totalOrders > 0 ? totalSatisfied * 100.0 / totalOrders : 0;

        return SimulationResultDto.builder()
                .testCases(testCaseResults)
                .allCustomerFeedback(allCustomerFeedback)
                .totalSimulatedOrders(totalOrders)
                .overallAvgWaitTime(avgWait)
                .overallSatisfactionRate(satisfaction)
                .mostEfficientBarista(mostEfficientBarista)
                .aggregatedBaristaPerformance(aggregatedBaristaPerformance)
                .build();
    }

    private TestCaseResultDto generateTestCase(
            int testCaseNumber,
            List<Barista> baristas,
            List<DrinkType> drinkTypes,
            Map<Long, BaristaStats> statsMap) {

        // EXACTLY 50 orders
        int orderCount = 50;

        List<Order> orders =
                generateRandomOrders(orderCount, drinkTypes);

        assignOrdersToBaristas(orders, baristas, statsMap);

        return calculateTestCaseMetrics(
                testCaseNumber, orders, baristas, statsMap);
    }

    private List<Order> generateRandomOrders(
            int orderCount,
            List<DrinkType> drinkTypes) {

        List<Order> orders = new ArrayList<>();

        LocalDateTime baseTime = LocalDateTime.now()
                .withHour(7).withMinute(0).withSecond(0).withNano(0);

        int windowMinutes = 180; // 7am–10am

        List<Integer> orderMinutes = new ArrayList<>();
        for (int i = 0; i < orderCount; i++)
            orderMinutes.add(random.nextInt(windowMinutes));

        Collections.sort(orderMinutes);

        for (int i = 0; i < orderCount; i++) {

            LocalDateTime orderTime =
                    baseTime.plusMinutes(orderMinutes.get(i));

            int itemCount = 1 + random.nextInt(3);
            List<OrderItem> items = new ArrayList<>();

            double totalPrice = 0;
            int totalPrep = 0;

            for (int j = 0; j < itemCount; j++) {
                DrinkType drink = selectDrinkByFrequency(drinkTypes);
                int quantity = 1 + random.nextInt(2);

                items.add(OrderItem.builder()
                        .drinkType(drink)
                        .quantity(quantity)
                        .build());

                totalPrice += drink.getPrice() * quantity;
                totalPrep += drink.getPrepTimeMinutes() * quantity;
            }

            orders.add(Order.builder()
                    .id((long) (i + 1))
                    .orderTime(orderTime)
                    .items(items)
                    .totalPrice(totalPrice)
                    .totalPrepTime(totalPrep)
                    .status(Order.OrderStatus.PENDING)
                    .build());
        }

        return orders;
    }

    private DrinkType selectDrinkByFrequency(List<DrinkType> drinks) {
        int total = drinks.stream()
                .mapToInt(DrinkType::getFrequencyPercent)
                .sum();

        int r = random.nextInt(total);

        int cumulative = 0;
        for (DrinkType d : drinks) {
            cumulative += d.getFrequencyPercent();
            if (r < cumulative)
                return d;
        }
        return drinks.get(0);
    }

    private void assignOrdersToBaristas(
            List<Order> orders,
            List<Barista> baristas,
            Map<Long, BaristaStats> statsMap) {

        Map<Long, LocalDateTime> availability = new HashMap<>();

        for (Barista b : baristas)
            availability.put(b.getId(),
                    LocalDateTime.now().withHour(7)
                            .withMinute(0).withSecond(0).withNano(0));

        for (Order order : orders) {

            Barista chosen = baristas.stream()
                    .min(Comparator.comparing(
                            b -> availability.get(b.getId())))
                    .orElse(baristas.get(0));

            LocalDateTime free =
                    availability.get(chosen.getId());

            LocalDateTime start =
                    order.getOrderTime().isAfter(free)
                            ? order.getOrderTime()
                            : free;

            LocalDateTime done =
                    start.plusMinutes(order.getTotalPrepTime());

            order.setCompletedTime(done);
            order.setAssignedBarista(chosen);
            order.setStatus(Order.OrderStatus.COMPLETED);

            availability.put(chosen.getId(), done);

            statsMap.get(chosen.getId())
                    .addOrder(order.getTotalPrepTime());
        }
    }

    private TestCaseResultDto calculateTestCaseMetrics(
            int testCaseNumber,
            List<Order> orders,
            List<Barista> baristas,
            Map<Long, BaristaStats> statsMap) {

        int satisfied = 0;
        int complaints = 0;
        double totalWait = 0;

        for (Order order : orders) {
            long wait =
                    java.time.Duration.between(
                                    order.getOrderTime(),
                                    order.getCompletedTime())
                            .toMinutes();

            totalWait += wait;

            if (wait < COMPLAINT_THRESHOLD_MINUTES)
                satisfied++;
            else
                complaints++;
        }

        double avgWait =
                orders.isEmpty() ? 0 : totalWait / orders.size();

        double satisfaction =
                orders.isEmpty() ? 0 :
                        satisfied * 100.0 / orders.size();

        double complaintRate =
                orders.isEmpty() ? 0 :
                        complaints * 100.0 / orders.size();

        List<BaristaPerformanceDto> performance =
                new ArrayList<>();

        for (Barista b : baristas)
            performance.add(statsMap.get(b.getId())
                    .toDto(orders.size()));

        return TestCaseResultDto.builder()
                .testCaseNumber(testCaseNumber)
                .totalOrders(orders.size())
                .avgWaitingTime(avgWait)
                .satisfactionRate(satisfaction)
                .complaintRate(complaintRate)
                .satisfiedCustomers(satisfied)
                .complainingCustomers(complaints)
                .baristaPerformances(performance)
                .status("COMPLETED")
                .build();
    }

    private static class BaristaStats {
        private final Long id;
        private final String name;
        private int ordersCompleted = 0;
        private int totalPrepTime = 0;

        BaristaStats(Long id, String name) {
            this.id = id;
            this.name = name;
        }

        void addOrder(int prep) {
            ordersCompleted++;
            totalPrepTime += prep;
        }

        BaristaPerformanceDto toDto(int totalOrders) {
            double workload =
                    totalOrders > 0
                            ? ordersCompleted * 100.0 / totalOrders
                            : 0;

            double avgPerHour =
                    totalPrepTime > 0
                            ? ordersCompleted * 60.0 / totalPrepTime
                            : 0;

            return BaristaPerformanceDto.builder()
                    .baristaId(id)
                    .baristaName(name)
                    .totalOrdersCompleted(ordersCompleted)
                    .totalPrepTimeMinutes(totalPrepTime)
                    .avgOrdersPerHour(avgPerHour)
                    .workloadPercentage(workload)
                    .currentStatus("IDLE")
                    .build();
        }
    }
}