package com.trainticket.config;

import com.trainticket.model.*;
import com.trainticket.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final StationRepository stationRepository;
    private final TrainRepository trainRepository;
    private final RouteRepository routeRepository;
    private final ScheduleRepository scheduleRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (stationRepository.count() > 0) return;

        log.info("Seeding database with sample train network data...");

        Station buc  = save(station("Bucharest Nord",       "Bucharest", "BUC"));
        Station sin  = save(station("Sinaia",               "Sinaia",    "SIN"));
        Station bra  = save(station("Brașov",               "Brașov",    "BRV"));
        Station sib  = save(station("Sibiu",                "Sibiu",     "SIB"));
        Station clj  = save(station("Cluj-Napoca",          "Cluj",      "CLJ"));
        Station ora  = save(station("Oradea",               "Oradea",    "ORA"));
        Station tms  = save(station("Timișoara Nord",       "Timișoara", "TMS"));
        Station iasi = save(station("Iași",                 "Iași",      "IAS"));
        Station suc  = save(station("Suceava",              "Suceava",   "SUC"));

        Train ir1581 = save(train("IR 1581", "Transylvania Express",  300, new BigDecimal("89.00")));
        Train ic500  = save(train("IC 500",  "Carpathian Intercity",  200, new BigDecimal("120.00")));
        Train r4021  = save(train("R 4021",  "Mountain Regional",     150, new BigDecimal("45.00")));
        Train ir1731 = save(train("IR 1731", "Moldova Express",       250, new BigDecimal("95.00")));
        Train ic600  = save(train("IC 600",  "Western Intercity",     200, new BigDecimal("110.00")));


        Route r1 = routeRepository.save(Route.builder()
                .name("Bucharest – Cluj via Brașov")
                .description("Main Trans-Carpathian line via Sinaia and Brașov")
                .build());
        addStop(r1, buc, 0, 0);
        addStop(r1, sin, 1, 90);
        addStop(r1, bra, 2, 150);
        addStop(r1, clj, 3, 330);
        routeRepository.save(r1);

        Route r2 = routeRepository.save(Route.builder()
                .name("Brașov – Cluj via Sibiu")
                .description("Southern Transylvanian line")
                .build());
        addStop(r2, bra, 0, 0);
        addStop(r2, sib, 1, 100);
        addStop(r2, clj, 2, 220);
        routeRepository.save(r2);

        Route r3 = routeRepository.save(Route.builder()
                .name("Cluj – Oradea")
                .description("Northwestern line to the border")
                .build());
        addStop(r3, clj, 0, 0);
        addStop(r3, ora, 1, 150);
        routeRepository.save(r3);

        Route r4 = routeRepository.save(Route.builder()
                .name("Timișoara – Cluj via Oradea")
                .description("Western Romania cross route")
                .build());
        addStop(r4, tms, 0, 0);
        addStop(r4, ora, 1, 120);
        addStop(r4, clj, 2, 270);
        routeRepository.save(r4);

        Route r5 = routeRepository.save(Route.builder()
                .name("Bucharest – Iași")
                .description("Moldovan Express route")
                .build());
        addStop(r5, buc, 0, 0);
        addStop(r5, suc, 1, 240);
        addStop(r5, iasi, 2, 330);
        routeRepository.save(r5);

        scheduleRepository.save(Schedule.builder().route(r1).train(ir1581).departureTime(LocalTime.of(6, 0)).operatingDays("MON,TUE,WED,THU,FRI,SAT,SUN").active(true).build());
        scheduleRepository.save(Schedule.builder().route(r1).train(ic500) .departureTime(LocalTime.of(12,30)).operatingDays("MON,TUE,WED,THU,FRI,SAT,SUN").active(true).build());
        scheduleRepository.save(Schedule.builder().route(r1).train(ir1581).departureTime(LocalTime.of(18, 0)).operatingDays("MON,TUE,WED,THU,FRI,SAT,SUN").active(true).build());
        scheduleRepository.save(Schedule.builder().route(r2).train(r4021) .departureTime(LocalTime.of(8, 0)).operatingDays("MON,TUE,WED,THU,FRI,SAT,SUN").active(true).build());
        scheduleRepository.save(Schedule.builder().route(r2).train(ic500) .departureTime(LocalTime.of(14, 0)).operatingDays("MON,TUE,WED,THU,FRI").active(true).build());
        scheduleRepository.save(Schedule.builder().route(r3).train(r4021) .departureTime(LocalTime.of(9, 0)).operatingDays("MON,TUE,WED,THU,FRI,SAT,SUN").active(true).build());
        scheduleRepository.save(Schedule.builder().route(r4).train(ic600) .departureTime(LocalTime.of(7, 30)).operatingDays("MON,TUE,WED,THU,FRI,SAT,SUN").active(true).build());
        scheduleRepository.save(Schedule.builder().route(r5).train(ir1731).departureTime(LocalTime.of(7, 0)).operatingDays("MON,TUE,WED,THU,FRI,SAT,SUN").active(true).build());
        scheduleRepository.save(Schedule.builder().route(r5).train(ir1731).departureTime(LocalTime.of(20,45)).operatingDays("MON,TUE,WED,THU,FRI,SAT,SUN").active(true).build());

        userRepository.save(User.builder()
                .fullName("Admin User")
                .email("admin@trainticket.com")
                .role(User.Role.ADMIN)
                .build());

        User alice = userRepository.save(User.builder()
                .fullName("Alice Popescu").email("alice@example.com").role(User.Role.CUSTOMER).build());
        User bob = userRepository.save(User.builder()
                .fullName("Bob Ionescu").email("bob@example.com").role(User.Role.CUSTOMER).build());

        bookingRepository.save(Booking.builder()
                .bookingReference("TT-SEED-00001")
                .user(alice).train(ir1581).originStation(buc).destinationStation(clj)
                .numberOfTickets(2).pricePerTicket(new BigDecimal("89.00")).totalPrice(new BigDecimal("178.00"))
                .travelDate(java.time.LocalDate.now().plusDays(3))
                .status(Booking.Status.CONFIRMED).build());

        bookingRepository.save(Booking.builder()
                .bookingReference("TT-SEED-00002")
                .user(bob).train(ir1581).originStation(buc).destinationStation(bra)
                .numberOfTickets(1).pricePerTicket(new BigDecimal("89.00")).totalPrice(new BigDecimal("89.00"))
                .travelDate(java.time.LocalDate.now().plusDays(3))
                .status(Booking.Status.CONFIRMED).build());

        log.info("✔ Database seeded: {} stations, {} trains, {} routes, {} schedules, {} bookings",
                stationRepository.count(), trainRepository.count(),
                routeRepository.count(), scheduleRepository.count(), bookingRepository.count());
    }

    private Station station(String name, String city, String code) {
        return Station.builder().name(name).city(city).code(code).build();
    }

    private Train train(String number, String name, int seats, BigDecimal price) {
        return Train.builder().trainNumber(number).name(name).totalSeats(seats).basePrice(price).build();
    }

    private Station save(Station s) { return stationRepository.save(s); }
    private Train save(Train t)     { return trainRepository.save(t); }

    private void addStop(Route route, Station station, int order, int minutesFromOrigin) {
        RouteStation rs = RouteStation.builder()
                .route(route).station(station)
                .stopOrder(order).minutesFromOrigin(minutesFromOrigin)
                .build();
        route.getRouteStations().add(rs);
    }
}
