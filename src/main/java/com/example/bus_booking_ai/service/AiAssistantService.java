package com.example.bus_booking_ai.service;

import com.example.bus_booking_ai.model.Bus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AiAssistantService {

    private final BookingService bookingService;

    @Value("${gemini.api.key:NONE}")
    private String geminiApiKey;

    public AiAssistantService(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    public String processUserQuery(String userMessage) {
        if (userMessage == null || userMessage.isBlank()) {
            return "Hi! Ask me things like: 'Show buses from Chennai to Madurai' or 'Cheapest bus to Coimbatore'.";
        }
        List<Bus> allBuses = bookingService.getAllBuses();

        if (geminiApiKey != null && !geminiApiKey.equalsIgnoreCase("NONE") && !geminiApiKey.isBlank()) {
            try {
                String geminiReply = callGeminiWithDatabaseContext(userMessage, allBuses);
                if (geminiReply != null && !geminiReply.isBlank()) {
                    return geminiReply;
                }
            } catch (Exception ignored) {
                return runSmartLocalAiEngine(userMessage, allBuses);
            }
        }
        return runSmartLocalAiEngine(userMessage, allBuses);
    }

    private String runSmartLocalAiEngine(String query, List<Bus> allBuses) {
        String q = query.toLowerCase(Locale.ROOT);
        if (q.contains("hello") || q.contains("hi") || q.contains("help")) {
            return "Hello! I am your AI Travel Assistant. I can help you find routes, compare AC/Non-AC fares, or recommend the best bus. Try asking: 'Buses from Chennai to Madurai' or 'Cheapest bus to Coimbatore'.";
        }

        List<String> knownCities = Arrays.asList("chennai", "madurai", "coimbatore", "bengaluru", "bangalore");
        List<String> foundCities = new ArrayList<>();
        for (String city : knownCities) {
            if (q.contains(city)) {
                foundCities.add(city.equals("bangalore") ? "bengaluru" : city);
            }
        }

        List<Bus> matched = new ArrayList<>(allBuses);
        if (foundCities.size() >= 2) {
            String src = foundCities.get(0);
            String dest = foundCities.get(1);
            matched = matched.stream()
                    .filter(b -> b.getSource().equalsIgnoreCase(src) && b.getDestination().equalsIgnoreCase(dest))
                    .collect(Collectors.toList());
        } else if (foundCities.size() == 1) {
            String city = foundCities.get(0);
            matched = matched.stream()
                    .filter(b -> b.getSource().equalsIgnoreCase(city) || b.getDestination().equalsIgnoreCase(city))
                    .collect(Collectors.toList());
        }

        if (q.contains("non-ac") || q.contains("non ac")) {
            matched = matched.stream()
                    .filter(b -> b.getBusType().toLowerCase(Locale.ROOT).contains("non-ac"))
                    .collect(Collectors.toList());
        } else if (q.contains("ac")) {
            matched = matched.stream()
                    .filter(b -> b.getBusType().toLowerCase(Locale.ROOT).contains("ac")
                            && !b.getBusType().toLowerCase(Locale.ROOT).contains("non-ac"))
                    .collect(Collectors.toList());
        }

        if (q.contains("sleeper")) {
            matched = matched.stream()
                    .filter(b -> b.getBusType().toLowerCase(Locale.ROOT).contains("sleeper"))
                    .collect(Collectors.toList());
        }

        if (matched.isEmpty()) {
            return "I couldn't find an exact bus matching that request. Currently available routes include: Chennai -> Madurai, Chennai -> Coimbatore, Chennai -> Bengaluru, and Madurai -> Chennai.";
        }

        if (q.contains("cheap") || q.contains("lowest") || q.contains("budget") || q.contains("price")) {
            matched.sort(Comparator.comparingDouble(bookingService::getSmartFare));
        }

        StringBuilder reply = new StringBuilder("Here are the best matching buses I found:\n\n");
        for (Bus b : matched) {
            double currentFare = bookingService.getSmartFare(b);
            reply.append("• ").append(b.getBusName())
                    .append(" (").append(b.getBusType()).append("): ")
                    .append(b.getSource()).append(" -> ").append(b.getDestination())
                    .append(" at ").append(b.getDepartureTime())
                    .append(" | ₹").append((int) currentFare)
                    .append(" (").append(b.getAvailableSeats()).append(" seats left)\n");
        }

        Bus topPick = matched.get(0);
        reply.append("\nAI Recommendation: ").append(topPick.getBusName())
                .append(" is your best option based on availability and comfort. Click 'Choose Seats' on the main page to book!");
        return reply.toString();
    }

    @SuppressWarnings("unchecked")
    private String callGeminiWithDatabaseContext(String userMessage, List<Bus> buses) {
        StringBuilder dbContext = new StringBuilder("Available buses in database:\n");
        for (Bus b : buses) {
            dbContext.append(String.format(Locale.ROOT,
                    "- %s (%s): %s to %s, Departure: %s, Fare: Rs.%s, Available Seats: %d%n",
                    b.getBusName(), b.getBusType(), b.getSource(), b.getDestination(),
                    b.getDepartureTime(), bookingService.getSmartFare(b), b.getAvailableSeats()));
        }

        String prompt = "You are a helpful AI bus booking assistant. Answer concisely using ONLY this live database:\n"
                + dbContext + "\nUser Question: " + userMessage;

        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key="
                + geminiApiKey;

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(8000);
        RestTemplate restTemplate = new RestTemplate(factory);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> part = Map.of("text", prompt);
        Map<String, Object> content = Map.of("parts", List.of(part));
        Map<String, Object> requestBody = Map.of("contents", List.of(content));

        ResponseEntity response = restTemplate.postForEntity(
                url, new HttpEntity<>(requestBody, headers), Map.class);

        Map<String, Object> body = response.getBody();
        if (body == null) return null;

        List> candidates = (List>) body.get("candidates");
        if (candidates == null || candidates.isEmpty()) return null;

        Map<String, Object> contentMap = (Map<String, Object>) candidates.get(0).get("content");
        if (contentMap == null) return null;

        List> parts = (List>) contentMap.get("parts");
        if (parts == null || parts.isEmpty()) return null;

        Object text = parts.get(0).get("text");
        return text != null ? text.toString() : null;
    }
}