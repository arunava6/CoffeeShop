package com.coffeeshop.repository;

import com.coffeeshop.entity.Barista;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BaristaRepository extends JpaRepository<Barista, Long> {
    Optional<Barista> findByName(String name);
}
