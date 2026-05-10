package com.trainticket.repository;

import com.trainticket.model.Route;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RouteRepository extends JpaRepository<Route, Long> {

    @Query("SELECT DISTINCT r FROM Route r " +
           "JOIN r.routeStations rs " +
           "WHERE rs.station.id = :stationId")
    List<Route> findRoutesContainingStation(@Param("stationId") Long stationId);

    @Query("SELECT DISTINCT r FROM Route r " +
           "JOIN r.routeStations rs1 JOIN r.routeStations rs2 " +
           "WHERE rs1.station.id = :originId AND rs2.station.id = :destinationId " +
           "AND rs1.stopOrder < rs2.stopOrder")
    List<Route> findDirectRoutes(@Param("originId") Long originId,
                                  @Param("destinationId") Long destinationId);
}
