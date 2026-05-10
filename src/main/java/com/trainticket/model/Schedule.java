package com.trainticket.model;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalTime;

@Entity
@Table(name = "schedules")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Schedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "train_id", nullable = false)
    private Train train;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "route_id", nullable = false)
    private Route route;

    /**
     * Departure time from the origin station of the route.
     */
    @NotNull
    @Column(name = "departure_time", nullable = false)
    private LocalTime departureTime;

    /**
     * Days of week this schedule runs: e.g. "MON,TUE,WED,THU,FRI"
     */
    @Column(name = "operating_days")
    @Builder.Default
    private String operatingDays = "MON,TUE,WED,THU,FRI,SAT,SUN";

    @Column(name = "active")
    @Builder.Default
    private boolean active = true;
}
