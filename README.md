# Aurelia-AI-coach---AI-based-bus-ticket-booking-system
# Aurelia AI Coach

A Spring Boot + Thymeleaf + H2 intercity coach reservation web app featuring dynamic surge pricing, interactive seat selection, printable e-boarding passes, booking cancellations, and an AI Travel Concierge with an automatic offline fallback.

## Highlights

* **Dynamic Surge Pricing:** Automatically applies a 15% fare bump when coach occupancy reaches 70% or higher.
* **Transactional Seat Locking:** Guards against duplicate seat reservations inside `@Transactional` booking logic and restores seats on cancellation.
* **Interactive Cabin & E-Boarding Pass:** Visual seat picker, live fare totals, and a print/PDF-ready boarding pass (`#AUR-<id>`).
* **AI Travel Concierge (`/api/chat`):** Answers route, fare, and comfort queries using a built-in offline engine, with optional Gemini API integration when `gemini.api.key` is configured.
* **H2 Console:** In-memory database inspection enabled at `/h2-console`.

## Tech Stack

* **Backend:** Java 21, Spring Boot (`spring-boot-starter-parent` 4.1.2), Spring Web, Spring Data JPA
* **Frontend:** Thymeleaf, Tailwind CSS (CDN)
* **Database:** H2 (in-memory)
* **Build Tool:** Maven Wrapper (`mvnw` / `mvnw.cmd`)

## Project Structure

```text
bus-booking-ai/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/example/bus_booking_ai/
│   │   │   ├── BusBookingAiApplication.java
│   │   │   ├── controller/BookingController.java
│   │   │   ├── model/ (Bus.java, Booking.java)
│   │   │   ├── repository/ (BusRepository.java, BookingRepository.java)
│   │   │   └── service/ (BookingService.java, AiAssistantService.java)
│   │   └── resources/
│   │       ├── application.properties
│   │       └── templates/ (index.html, seats.html, ticket.html, bookings.html)
│   └── test/
└── README.md
