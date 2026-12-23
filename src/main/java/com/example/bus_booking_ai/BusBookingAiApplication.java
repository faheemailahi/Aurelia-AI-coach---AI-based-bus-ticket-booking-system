package com.example.bus_booking_ai;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.example.bus_booking_ai.model.Bus;
import com.example.bus_booking_ai.repository.BusRepository;

@SpringBootApplication
public class BusBookingAiApplication {

    public static void main(String[] args) {
        SpringApplication.run(BusBookingAiApplication.class, args);
    }

    @Bean
    CommandLineRunner loadSampleData(BusRepository busRepository) {
        return args -> {
            if (busRepository.count() == 0) {
                busRepository.save(new Bus("KPN Travels", "AC Sleeper", "Chennai", "Madurai", "09:30 PM", 950.0, 20));
                busRepository.save(new Bus("Parveen Travels", "AC Semi-Sleeper", "Chennai", "Madurai", "10:15 PM", 800.0, 24));
                busRepository.save(new Bus("SRS Travels", "Volvo Multi-Axle AC", "Chennai", "Coimbatore", "11:00 PM", 1100.0, 20));
                busRepository.save(new Bus("SETC Express", "Non-AC Seater", "Chennai", "Coimbatore", "08:00 PM", 550.0, 30));
                busRepository.save(new Bus("VRL Logistics", "AC Sleeper", "Chennai", "Bengaluru", "10:30 PM", 850.0, 20));
                busRepository.save(new Bus("GreenLine Travels", "AC Sleeper", "Madurai", "Chennai", "09:00 PM", 920.0, 20));
            }
        };
    }
}

