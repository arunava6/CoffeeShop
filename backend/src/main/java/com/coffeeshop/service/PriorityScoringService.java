package com.coffeeshop.service;

import com.coffeeshop.entity.Order;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
public class PriorityScoringService {

    public int calculatePriorityScore(Order order) {
        LocalDateTime now = LocalDateTime.now();
        long waitTimeMinutes = Duration.between(order.getOrderTime(), now).toMinutes();

        double waitScore = Math.min((waitTimeMinutes / 10.0) * 100.0, 100.0);

        int totalPrepTime = order.getTotalPrepTime();
        double complexityScore = Math.max(0.0, 100.0 - ((totalPrepTime - 1) * 20.0));

        double loyaltyScore = order.getCustomer().isGoldMember() ? 100.0 : 0.0;

        double urgencyScore = 0.0;
        if (waitTimeMinutes >= 8) {
            urgencyScore = 100.0;
        } else if (waitTimeMinutes >= 5) {
            urgencyScore = ((waitTimeMinutes - 5.0) / 3.0) * 50.0; // Gradual increase from 5-8 mins
        }

        // Calculate weighted sum (total possible: 100 points)
        double weightedScore = (waitScore * 0.40) +
                (complexityScore * 0.25) +
                (loyaltyScore * 0.10) +
                (urgencyScore * 0.25);

        int finalScore = (int) Math.round(weightedScore);

        if (waitTimeMinutes > 8) {
            finalScore += 50;
            order.setEmergency(true);
        } else {
            order.setEmergency(false);
        }

        // Cap at 150 to account for emergency boost
        return Math.min(finalScore, 150);
    }
}
