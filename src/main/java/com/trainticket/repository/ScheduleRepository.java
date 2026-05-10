package com.trainticket.repository;

import com.trainticket.model.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ScheduleRepository extends JpaRepository<Schedule, Long> {

    List<Schedule> findByTrainId(Long trainId);

    List<Schedule> findByRouteId(Long routeId);

    @Query("SELECT s FROM Schedule s WHERE s.active = true " +
           "AND s.route.id IN " +
           "(SELECT DISTINCT rs.route.id FROM RouteStation rs WHERE rs.station.id = :stationId)")
    List<Schedule> findActiveSchedulesByStation(@Param("stationId") Long stationId);

    @Query("SELECT s FROM Schedule s WHERE s.active = true " +
           "AND s.route.id = :routeId ORDER BY s.departureTime")
    List<Schedule> findActiveByRoute(@Param("routeId") Long routeId);

    List<Schedule> findByActiveTrue();
}
