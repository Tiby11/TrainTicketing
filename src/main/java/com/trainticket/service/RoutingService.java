package com.trainticket.service;

import com.trainticket.dto.RouteSearchResult;
import com.trainticket.dto.RouteSearchResult.JourneyLeg;
import com.trainticket.exception.NoRouteFoundException;
import com.trainticket.exception.ResourceNotFoundException;
import com.trainticket.model.*;
import com.trainticket.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.*;

/**
 * Route search service using Breadth-First Search to find
 * direct and one-changeover journeys between any two stations.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class RoutingService {

    private final StationRepository stationRepository;
    private final RouteRepository routeRepository;
    private final ScheduleRepository scheduleRepository;
    private final DynamicPricingService dynamicPricingService;

    /**
     * Main entry point: find all possible journeys (direct + one changeover)
     * between origin and destination stations.
     */
    @Transactional(readOnly = true)
    public List<RouteSearchResult> findJourneys(Long originId, Long destinationId) {
        Station origin = stationRepository.findById(originId)
                .orElseThrow(() -> new ResourceNotFoundException("Station", originId));
        Station destination = stationRepository.findById(destinationId)
                .orElseThrow(() -> new ResourceNotFoundException("Station", destinationId));

        if (originId.equals(destinationId)) {
            throw new IllegalArgumentException("Origin and destination must be different stations.");
        }

        log.debug("Searching journeys: {} → {}", origin.getName(), destination.getName());

        List<RouteSearchResult> results = new ArrayList<>();

        results.addAll(findDirectJourneys(origin, destination));

        if (results.isEmpty()) {
            results.addAll(findChangeoverJourneys(origin, destination));
        }

        if (results.isEmpty()) {
            throw new NoRouteFoundException(origin.getName(), destination.getName());
        }

        results.sort(Comparator.comparingInt(RouteSearchResult::getTotalDurationMinutes));
        return results;
    }

    private List<RouteSearchResult> findDirectJourneys(Station origin, Station destination) {
        List<RouteSearchResult> results = new ArrayList<>();
        List<Route> directRoutes = routeRepository.findDirectRoutes(origin.getId(), destination.getId());

        for (Route route : directRoutes) {
            List<Schedule> schedules = scheduleRepository.findActiveByRoute(route.getId());

            for (Schedule schedule : schedules) {
                RouteStation originStop = findStop(route, origin.getId());
                RouteStation destStop = findStop(route, destination.getId());
                if (originStop == null || destStop == null) continue;

                int depOffset = originStop.getMinutesFromOrigin();
                int arrOffset = destStop.getMinutesFromOrigin();
                int duration = arrOffset - depOffset;

                LocalTime departure = schedule.getDepartureTime().plusMinutes(depOffset);
                LocalTime arrival = schedule.getDepartureTime().plusMinutes(arrOffset);

                Train train = schedule.getTrain();
                int available = dynamicPricingService.getAvailableSeats(train.getId(), train.getTotalSeats());
                BigDecimal effective = dynamicPricingService.getEffectivePrice(
                        train.getId(), train.getTotalSeats(), train.getBasePrice());

                JourneyLeg leg = JourneyLeg.builder()
                        .train(train)
                        .boardingStation(origin)
                        .alightingStation(destination)
                        .departureTime(departure)
                        .arrivalTime(arrival)
                        .durationMinutes(duration)
                        .price(train.getBasePrice())
                        .dynamicPrice(effective)
                        .availableSeats(available)
                        .build();

                results.add(RouteSearchResult.builder()
                        .legs(List.of(leg))
                        .directRoute(true)
                        .totalDurationMinutes(duration)
                        .totalBasePrice(effective)
                        .build());
            }
        }
        return results;
    }

    private List<RouteSearchResult> findChangeoverJourneys(Station origin, Station destination) {
        List<RouteSearchResult> results = new ArrayList<>();

        List<Route> allRoutes = routeRepository.findAll();

        Map<Long, List<Route>> stationRouteMap = new HashMap<>();
        for (Route route : allRoutes) {
            for (RouteStation rs : route.getRouteStations()) {
                stationRouteMap
                        .computeIfAbsent(rs.getStation().getId(), k -> new ArrayList<>())
                        .add(route);
            }
        }

        Queue<BfsNode> queue = new LinkedList<>();
        queue.add(new BfsNode(origin.getId(), new ArrayList<>(), new HashSet<>(Set.of(origin.getId()))));

        while (!queue.isEmpty()) {
            BfsNode current = queue.poll();

            if (current.legs.size() >= 2) continue;

            List<Route> routesFromHere = stationRouteMap.getOrDefault(current.stationId, List.of());

            for (Route route : routesFromHere) {
                RouteStation boardingStop = findStop(route, current.stationId);
                if (boardingStop == null) continue;

                for (RouteStation rs : route.getRouteStations()) {
                    if (rs.getStopOrder() <= boardingStop.getStopOrder()) continue;
                    if (current.visited.contains(rs.getStation().getId())) continue;

                    List<Schedule> schedules = scheduleRepository.findActiveByRoute(route.getId());
                    for (Schedule schedule : schedules) {
                        Train train = schedule.getTrain();
                        int depOff = boardingStop.getMinutesFromOrigin();
                        int arrOff = rs.getMinutesFromOrigin();
                        int duration = arrOff - depOff;

                        LocalTime dep = schedule.getDepartureTime().plusMinutes(depOff);
                        LocalTime arr = schedule.getDepartureTime().plusMinutes(arrOff);

                        int available = dynamicPricingService.getAvailableSeats(train.getId(), train.getTotalSeats());
                        BigDecimal effective = dynamicPricingService.getEffectivePrice(
                                train.getId(), train.getTotalSeats(), train.getBasePrice());

                        Station boardingStn = stationRepository.findById(current.stationId).orElseThrow();
                        Station alightStn = rs.getStation();

                        JourneyLeg leg = JourneyLeg.builder()
                                .train(train)
                                .boardingStation(boardingStn)
                                .alightingStation(alightStn)
                                .departureTime(dep)
                                .arrivalTime(arr)
                                .durationMinutes(duration)
                                .price(train.getBasePrice())
                                .dynamicPrice(effective)
                                .availableSeats(available)
                                .build();

                        List<JourneyLeg> newLegs = new ArrayList<>(current.legs);
                        newLegs.add(leg);

                        if (rs.getStation().getId().equals(destination.getId())) {
                            int totalDuration = newLegs.stream()
                                    .mapToInt(JourneyLeg::getDurationMinutes).sum();
                            BigDecimal totalPrice = newLegs.stream()
                                    .map(JourneyLeg::getDynamicPrice)
                                    .reduce(BigDecimal.ZERO, BigDecimal::add);

                            results.add(RouteSearchResult.builder()
                                    .legs(newLegs)
                                    .directRoute(false)
                                    .totalDurationMinutes(totalDuration)
                                    .totalBasePrice(totalPrice)
                                    .build());
                        } else {
                            // Continue BFS
                            Set<Long> newVisited = new HashSet<>(current.visited);
                            newVisited.add(rs.getStation().getId());
                            queue.add(new BfsNode(rs.getStation().getId(), newLegs, newVisited));
                        }
                    }
                }
            }
        }

        return results;
    }

    private RouteStation findStop(Route route, Long stationId) {
        return route.getRouteStations().stream()
                .filter(rs -> rs.getStation().getId().equals(stationId))
                .findFirst()
                .orElse(null);
    }

    private static class BfsNode {
        final Long stationId;
        final List<JourneyLeg> legs;
        final Set<Long> visited;
        BfsNode(Long stationId, List<JourneyLeg> legs, Set<Long> visited) {
            this.stationId = stationId;
            this.legs = legs;
            this.visited = visited;
        }
    }
}
