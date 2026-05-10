package com.trainticket.model;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import lombok.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Entity
@Table(name = "routes")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Route {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, unique = true)
    private String name;

    @Column
    private String description;

    @OneToMany(mappedBy = "route", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("stopOrder ASC")
    @Builder.Default
    private List<RouteStation> routeStations = new ArrayList<>();

    @OneToMany(mappedBy = "route", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Schedule> schedules = new ArrayList<>();

    /**
     * Returns the ordered list of stations on this route.
     */
    public List<Station> getOrderedStations() {
        return routeStations.stream()
                .sorted(Comparator.comparingInt(RouteStation::getStopOrder))
                .map(RouteStation::getStation)
                .collect(java.util.stream.Collectors.toList());
    }

    public Station getOrigin() {
        return routeStations.stream()
                .min(Comparator.comparingInt(RouteStation::getStopOrder))
                .map(RouteStation::getStation)
                .orElse(null);
    }

    public Station getDestination() {
        return routeStations.stream()
                .max(Comparator.comparingInt(RouteStation::getStopOrder))
                .map(RouteStation::getStation)
                .orElse(null);
    }
}
