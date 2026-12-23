package com.example.bus_booking_ai.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.bus_booking_ai.model.Bus;

public interface BusRepository extends JpaRepository<Bus, Long> {
    List<Bus> findBySourceIgnoreCaseAndDestinationIgnoreCase(String source, String destination);
}