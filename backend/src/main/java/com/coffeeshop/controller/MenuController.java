package com.coffeeshop.controller;

import com.coffeeshop.entity.DrinkType;
import com.coffeeshop.repository.DrinkTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/menu")
@RequiredArgsConstructor
public class MenuController {

    private final DrinkTypeRepository drinkTypeRepository;

    @GetMapping
    public ResponseEntity<List<DrinkType>> getMenu() {
        return ResponseEntity.ok(drinkTypeRepository.findAll());
    }
}
