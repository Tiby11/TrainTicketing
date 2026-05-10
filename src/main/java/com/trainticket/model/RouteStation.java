package com.trainticket.model;

import javax.persistence.*;
import lombok.*;

import java.time.Duration;

@Entity
@Table(name = "route_stations",
       uniqueConstraints = @UniqueConstraint(columnNames = {"route_id", "stop_order"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RouteStation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "route_id", nullable = false)
    private Route route;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "station_id", nullable = false)
    private Station station;

    @Column(name = "stop_order", nullable = false)
    private int stopOrder;

    /**
     * Minutes offset from the route's departure time.
     * e.g. 0 = departure station, 60 = 60 minutes after departure, etc.
     */
    @Column(name = "minutes_from_origin", nullable = false)
    private int minutesFromOrigin;
}
