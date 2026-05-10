# 🚂 TrainTicket RO — Java Spring Boot Train Ticketing Application

A production-ready train ticketing system built with Java 17, Spring Boot 3, Spring Data JPA, H2 (in-memory), and Thymeleaf + Bootstrap 5.

---

## Features

### Problem 1 (Mandatory)
- **Ticket Booking** — Book 1–10 tickets per transaction. Pessimistic DB-level locking prevents overbooking under concurrent load. Async confirmation email logged to console.
- **Route Search** — BFS algorithm finds direct and one-changeover journeys between any two stations. Clear error shown if no route exists.
- **Admin Panel** — Full CRUD for trains, stations, routes, and schedules. Set delays with async passenger email notifications.

### Problem 2 (Dynamic Pricing Engine)
- Prices automatically increase **+15%** when a train's available seats drop below **20% capacity**.
- Displayed live in the UI with visual indicators.

---

## Quick Start

```bash
# Clone and run
git clone https://github.com/Tiby11/TrainTicketing.git
cd train-ticketing
./mvnw spring-boot:run
```

Open: [http://localhost:8080](http://localhost:8080)  
H2 Console: [http://localhost:8080/h2-console](http://localhost:8080/h2-console) (JDBC URL: `jdbc:h2:mem:traindb`)

---

## Architecture

```
src/main/java/com/trainticket/
├── config/          # AsyncConfig, DataSeeder
├── controller/      # HomeController, BookingController, AdminController
├── dto/             # BookingRequest, RouteSearchResult
├── exception/       # NoRouteFoundException, OverbookingException, ResourceNotFoundException
├── model/           # Train, Station, Route, RouteStation, Schedule, Booking, User
├── repository/      # Spring Data JPA repositories
└── service/         # BookingService, RoutingService, TrainService,
                     # StationService, RouteService,
                     # DynamicPricingService, NotificationService
```

---

## Example Flows

### Search for a journey
1. Home page → select **Bucharest Nord** → **Cluj-Napoca** → click **Search Trains**
2. Results show direct routes and any changeover options with departure/arrival times and dynamic pricing

### Book tickets
1. Click **Book This Journey** or go to `/booking/new`
2. Fill in name, email, date, and ticket count
3. Submit → confirmation page with reference code
4. Check server logs for mock email output

### Admin operations
Go to `/admin`:
- **Trains**: Add/edit/delete trains, set delay (triggers async notifications to all passengers)
- **Stations**: Add/edit/delete stations
- **Routes**: Create routes, assign ordered stops with minute offsets, add schedules
- **Bookings**: View all bookings or filter by train

### Delay notification example (server log)
```
╔══════════════════════════════════════════════════════╗
║              DELAY NOTIFICATION EMAIL (MOCK)         ║
║ TO      : alice@example.com                          ║
║ SUBJECT : ⚠ Delay Notice – Train IR 1581            ║
║ Train Transylvania Express (IR 1581)                 ║
║ is currently delayed by 30 minute(s).                ║
╚══════════════════════════════════════════════════════╝
```

---

## Pre-loaded Sample Data

| Entity    | Examples                                         |
|-----------|--------------------------------------------------|
| Stations  | Bucharest Nord, Sinaia, Brașov, Sibiu, Cluj, Oradea, Timișoara, Iași, Suceava |
| Trains    | IR 1581 Transylvania Express, IC 500 Carpathian Intercity, R 4021 Mountain Regional, IR 1731 Moldova Express, IC 600 Western Intercity |
| Routes    | Bucharest–Cluj via Brașov, Brașov–Cluj via Sibiu, Cluj–Oradea, Timișoara–Cluj via Oradea, Bucharest–Iași |
| Schedules | Multiple daily departures per route               |

---

## Tech Stack

- Java 17 · Spring Boot 3.2 · Spring Data JPA · H2 · Thymeleaf · Bootstrap 5
- `@Async` + `ThreadPoolTaskExecutor` for non-blocking email notifications
- `PESSIMISTIC_WRITE` JPA lock on Train row during booking
- `@Version` optimistic locking field on Train entity
- BFS routing algorithm for multi-leg journey search
