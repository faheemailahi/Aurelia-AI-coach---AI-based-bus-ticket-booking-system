package com.example.bus_booking_ai.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.example.bus_booking_ai.model.Booking;
import com.example.bus_booking_ai.model.Bus;
import com.example.bus_booking_ai.service.AiAssistantService;
import com.example.bus_booking_ai.service.BookingService;

@Controller
public class BookingController {

    private final BookingService bookingService;
    private final AiAssistantService aiAssistantService;

    public BookingController(BookingService bookingService, AiAssistantService aiAssistantService) {
        this.bookingService = bookingService;
        this.aiAssistantService = aiAssistantService;
    }

    @GetMapping("/")
    public String home(@RequestParam(required = false) String source,
                       @RequestParam(required = false) String destination,
                       Model model) {
        List<Bus> buses = bookingService.searchBuses(source, destination);
        Map<Long, Double> smartFares = new HashMap<>();
        for (Bus b : buses) {
            smartFares.put(b.getId(), bookingService.getSmartFare(b));
        }
        model.addAttribute("buses", buses);
        model.addAttribute("smartFares", smartFares);
        model.addAttribute("source", source != null ? source : "");
        model.addAttribute("destination", destination != null ? destination : "");
        return "index";
    }

    @GetMapping("/seats/{busId}")
    public String selectSeats(@PathVariable Long busId, Model model) {
        Bus bus = bookingService.getBusById(busId);
        double smartFare = bookingService.getSmartFare(bus);
        Set<String> bookedSeats = bookingService.getBookedSeatsForBus(busId);
        List<String> allSeatLabels = new ArrayList<>();
        for (int i = 1; i <= bus.getTotalSeats(); i++) {
            allSeatLabels.add("S" + i);
        }
        model.addAttribute("bus", bus);
        model.addAttribute("smartFare", smartFare);
        model.addAttribute("isSurge", smartFare > bus.getFare());
        model.addAttribute("allSeatLabels", allSeatLabels);
        model.addAttribute("bookedSeats", bookedSeats);
        return "seats";
    }

    @PostMapping("/book")
    public String confirmBooking(@RequestParam Long busId,
                                  @RequestParam String passengerName,
                                  @RequestParam String passengerPhone,
                                  @RequestParam(required = false) List<String> selectedSeats,
                                  Model model) {
        Booking booking = bookingService.createBooking(busId, passengerName, passengerPhone, selectedSeats);
        model.addAttribute("booking", booking);
        return "ticket";
    }

    @GetMapping("/bookings")
    public String viewAllBookings(Model model) {
        model.addAttribute("bookings", bookingService.getAllBookings());
        return "bookings";
    }

    @PostMapping("/bookings/{bookingId}/cancel")
    public String cancelBooking(@PathVariable Long bookingId) {
        bookingService.cancelBooking(bookingId);
        return "redirect:/bookings";
    }

    @PostMapping("/api/chat")
    @ResponseBody
    public Map<String, String> chatWithAi(@RequestBody Map<String, String> payload) {
        String userMessage = payload != null ? payload.get("message") : "";
        String reply = aiAssistantService.processUserQuery(userMessage);
        return Map.of("reply", reply);
    }
}