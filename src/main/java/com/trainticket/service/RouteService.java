package com.trainticket.service;

import com.trainticket.exception.ResourceNotFoundException;
import com.trainticket.model.*;
import com.trainticket.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class RouteService {

    private final RouteRepository routeRepository;
    private final StationRepository stationRepository;
    private final ScheduleRepository scheduleRepository;
    private final TrainRepository trainRepository;

    public List<Route> getAll() { return routeRepository.findAll(); }

    public Route getById(Long id) {
        return routeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Route", id));
    }

    @Transactional
    public Route createRoute(String name, String description) {
        Route r = Route.builder().name(name).description(description).build();
        return routeRepository.save(r);
    }

    @Transactional
    public Route updateRoute(Long id, String name, String description) {
        Route r = getById(id);
        r.setName(name);
        r.setDescription(description);
        return routeRepository.save(r);
    }

    @Transactional
    public void deleteRoute(Long id) {
        routeRepository.deleteById(id);
    }

    /**
     * Replaces all stops on a route with a new ordered list.
     * stationIds must be ordered from origin to destination.
     * minuteOffsets gives travel time (in minutes) from origin for each stop.
     */
    @Transactional
    public Route setRouteStations(Long routeId,
                                   List<Long> stationIds,
                                   List<Integer> minuteOffsets) {
        Route route = getById(routeId);
        route.getRouteStations().clear();
        routeRepository.save(route);

        for (int i = 0; i < stationIds.size(); i++) {
            final Long stationId = stationIds.get(i);
            final int offset = minuteOffsets.get(i);
            final int order = i;
            Station station = stationRepository.findById(stationId)
                    .orElseThrow(() -> new ResourceNotFoundException("Station", stationId));
            RouteStation rs = RouteStation.builder()
                    .route(route)
                    .station(station)
                    .stopOrder(order)
                    .minutesFromOrigin(offset)
                    .build();
            route.getRouteStations().add(rs);
        }
        return routeRepository.save(route);
    }

    @Transactional
    public Schedule addSchedule(Long routeId, Long trainId, LocalTime departureTime, String operatingDays) {
        Route route = getById(routeId);
        Train train = trainRepository.findById(trainId)
                .orElseThrow(() -> new ResourceNotFoundException("Train", trainId));

        Schedule schedule = Schedule.builder()
                .route(route)
                .train(train)
                .departureTime(departureTime)
                .operatingDays(operatingDays)
                .active(true)
                .build();
        return scheduleRepository.save(schedule);
    }

    public List<Schedule> getAllSchedules() {
        return scheduleRepository.findAll();
    }

    public Schedule getScheduleById(Long id) {
        return scheduleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Schedule", id));
    }

    @Transactional
    public void deleteSchedule(Long id) {
        scheduleRepository.deleteById(id);
    }
}
