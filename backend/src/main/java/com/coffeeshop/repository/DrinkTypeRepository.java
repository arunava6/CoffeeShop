package com.coffeeshop.repository;

import com.coffeeshop.entity.DrinkType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DrinkTypeRepository extends JpaRepository<DrinkType, Long> {
    Optional<DrinkType> findByName(String name);
}
