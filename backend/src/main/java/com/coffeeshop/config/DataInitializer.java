package com.coffeeshop.config;

import com.coffeeshop.entity.*;
import com.coffeeshop.repository.BaristaRepository;
import com.coffeeshop.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final BaristaRepository baristaRepository;
    private final com.coffeeshop.repository.DrinkTypeRepository drinkTypeRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Create Admin
        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .role(User.Role.ADMIN)
                    .isGoldMember(false)
                    .build();
            userRepository.save(admin);
        }

        // Create 3 Baristas (Alice, Bob, Charlie)
        createBaristaIfNotExists("Alice", "alice");
        createBaristaIfNotExists("Bob", "bob");
        createBaristaIfNotExists("Charlie", "charlie");

        // Initialize Menu (DrinkTypes) - Bean & Brew specific
        initializeMenu();

        // Create sample customers (including gold members)
        createCustomerIfNotExists("customer1@email.com", false);
        createCustomerIfNotExists("customer2@email.com", false);
        createCustomerIfNotExists("customer3@email.com", false);
        createCustomerIfNotExists("gold1@customer.com", true);
        createCustomerIfNotExists("gold2@customer.com", true);
    }

    private void initializeMenu() {
        // Bean & Brew Drink Menu (Updated with rupee prices)
        // Cold Brew: 1 min, 25% frequency, ₹120
        createDrinkIfNotExists("Cold Brew", 1, 120, 25);
        // Espresso: 2 min, 20% frequency, ₹150
        createDrinkIfNotExists("Espresso", 2, 150, 20);
        // Americano: 2 min, 15% frequency, ₹140
        createDrinkIfNotExists("Americano", 2, 140, 15);
        // Cappuccino: 4 min, 20% frequency, ₹180
        createDrinkIfNotExists("Cappuccino", 4, 180, 20);
        // Latte: 4 min, 12% frequency, ₹200
        createDrinkIfNotExists("Latte", 4, 200, 12);
        // Specialty (Mocha): 6 min, 8% frequency, ₹250
        createDrinkIfNotExists("Mocha", 6, 250, 8);
    }

    private void createDrinkIfNotExists(String name, int prepTime, double price, int freq) {
        if (drinkTypeRepository.findByName(name).isEmpty()) {
            DrinkType drink = DrinkType.builder()
                    .name(name)
                    .prepTimeMinutes(prepTime)
                    .price(price)
                    .frequencyPercent(freq)
                    .build();
            drinkTypeRepository.save(drink);
        }
    }

    private void createBaristaIfNotExists(String name, String username) {
        if (baristaRepository.findByName(name).isEmpty()) {
            Barista barista = Barista.builder()
                    .name(name)
                    .status(Barista.BaristaStatus.IDLE)
                    .currentOrdersCount(0)
                    .totalPrepTimeMinutes(0)
                    .build();
            baristaRepository.save(barista);

            if (userRepository.findByUsername(username).isEmpty()) {
                User user = User.builder()
                        .username(username)
                        .password(passwordEncoder.encode("password"))
                        .role(User.Role.BARISTA)
                        .build();
                userRepository.save(user);
            }
        }
    }

    private void createCustomerIfNotExists(String username, boolean isGoldMember) {
        if (userRepository.findByUsername(username).isEmpty()) {
            User customer = User.builder()
                    .username(username)
                    .password(passwordEncoder.encode("password"))
                    .role(User.Role.CUSTOMER)
                    .isGoldMember(isGoldMember)
                    .build();
            userRepository.save(customer);
        }
    }
}
