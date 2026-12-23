package com.example.bus_booking_ai.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String passengerName;
    private String passengerPhone;
    private String seatNumbers;   // e.g., "S1, S2"
    private int seatsBooked;
    private double totalAmount;
    private LocalDateTime bookingTime;

    @ManyToOne
    @JoinColumn(name = "bus_id")
    private Bus bus;

    public Booking() {}

    public Booking(String passengerName, String passengerPhone, String seatNumbers,
                   int seatsBooked, double totalAmount, Bus bus) {
        this.passengerName = passengerName;
        this.passengerPhone = passengerPhone;
        this.seatNumbers = seatNumbers;
        this.seatsBooked = seatsBooked;
        this.totalAmount = totalAmount;
        this.bus = bus;
        this.bookingTime = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPassengerName() { return passengerName; }
    public void setPassengerName(String passengerName) { this.passengerName = passengerName; }

    public String getPassengerPhone() { return passengerPhone; }
    public void setPassengerPhone(String passengerPhone) { this.passengerPhone = passengerPhone; }

    public String getSeatNumbers() { return seatNumbers; }
    public void setSeatNumbers(String seatNumbers) { this.seatNumbers = seatNumbers; }

    public int getSeatsBooked() { return seatsBooked; }
    public void setSeatsBooked(int seatsBooked) { this.seatsBooked = seatsBooked; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public LocalDateTime getBookingTime() { return bookingTime; }
    public void setBookingTime(LocalDateTime bookingTime) { this.bookingTime = bookingTime; }

    public Bus getBus() { return bus; }
    public void setBus(Bus bus) { this.bus = bus; }
}
