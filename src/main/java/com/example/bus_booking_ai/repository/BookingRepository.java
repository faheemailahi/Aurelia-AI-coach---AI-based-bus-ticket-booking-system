package com.example.bus_booking_ai.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.bus_booking_ai.model.Booking;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByBusId(Long busId);
    List<Booking> findByPassengerPhoneContainingIgnoreCase(String phone);
}