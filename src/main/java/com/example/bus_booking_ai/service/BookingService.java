package com.example.bus_booking_ai.service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.bus_booking_ai.model.Booking;
import com.example.bus_booking_ai.model.Bus;
import com.example.bus_booking_ai.repository.BookingRepository;
import com.example.bus_booking_ai.repository.BusRepository;

@Service
public class BookingService {

    private final BusRepository busRepository;
    private final BookingRepository bookingRepository;

    public BookingService(BusRepository busRepository, BookingRepository bookingRepository) {
        this.busRepository = busRepository;
        this.bookingRepository = bookingRepository;
    }

    public List<Bus> getAllBuses() {
        return busRepository.findAll();
    }

    public List<Bus> searchBuses(String source, String destination) {
        String s = source == null ? "" : source.trim();
        String d = destination == null ? "" : destination.trim();
        if (s.isEmpty() && d.isEmpty()) {
            return busRepository.findAll();
        }
        if (!s.isEmpty() && !d.isEmpty()) {
            return busRepository.findBySourceIgnoreCaseAndDestinationIgnoreCase(s, d);
        }
        String query = s.isEmpty() ? d : s;
        return busRepository.findAll().stream()
                .filter(b -> b.getSource().equalsIgnoreCase(query) || b.getDestination().equalsIgnoreCase(query))
                .toList();
    }

    public Bus getBusById(Long id) {
        return busRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Bus not found with ID: " + id));
    }

    public double getSmartFare(Bus bus) {
        if (bus.getTotalSeats() <= 0) return bus.getFare();
        double occupancyRate = 1.0 - ((double) bus.getAvailableSeats() / bus.getTotalSeats());
        return occupancyRate >= 0.70 ? Math.round(bus.getFare() * 1.15) : bus.getFare();
    }

    public Set<String> getBookedSeatsForBus(Long busId) {
        List<Booking> bookings = bookingRepository.findByBusId(busId);
        Set<String> booked = new LinkedHashSet<>();
        for (Booking b : bookings) {
            if (b.getSeatNumbers() != null && !b.getSeatNumbers().isBlank()) {
                for (String seat : b.getSeatNumbers().split(",")) {
                    booked.add(seat.trim().toUpperCase(Locale.ROOT));
                }
            }
        }
        return booked;
    }

    @Transactional
    public Booking createBooking(Long busId, String passengerName, String passengerPhone, List<String> selectedSeats) {
        if (selectedSeats == null || selectedSeats.isEmpty()) {
            throw new IllegalArgumentException("Please select at least one seat.");
        }
        List<String> normalizedSeats = selectedSeats.stream()
                .map(s -> s.trim().toUpperCase(Locale.ROOT))
                .distinct()
                .toList();

        Bus bus = getBusById(busId);
        Set<String> alreadyBooked = getBookedSeatsForBus(busId);
        for (String seat : normalizedSeats) {
            if (alreadyBooked.contains(seat)) {
                throw new IllegalStateException("Seat " + seat + " was just reserved by another passenger.");
            }
        }
        if (bus.getAvailableSeats() < normalizedSeats.size()) {
            throw new IllegalStateException("Not enough seats available.");
        }

        double farePerSeat = getSmartFare(bus);
        double totalAmount = farePerSeat * normalizedSeats.size();
        bus.setAvailableSeats(bus.getAvailableSeats() - normalizedSeats.size());
        busRepository.save(bus);

        Booking booking = new Booking(
                passengerName.trim(),
                passengerPhone.trim(),
                String.join(", ", normalizedSeats),
                normalizedSeats.size(),
                totalAmount,
                bus
        );
        return bookingRepository.save(booking);
    }

    @Transactional
    public void cancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + bookingId));
        Bus bus = booking.getBus();
        if (bus != null) {
            int restored = Math.min(bus.getTotalSeats(), bus.getAvailableSeats() + booking.getSeatsBooked());
            bus.setAvailableSeats(restored);
            busRepository.save(bus);
        }
        bookingRepository.delete(booking);
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }
}