package com.trainticket.dto;

import com.trainticket.model.Station;
import com.trainticket.model.Train;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RouteSearchResult {

    /**
     * Each "leg" represents one train segment of the journey.
     */
    private List<JourneyLeg> legs;
    private boolean directRoute;
    private int totalDurationMinutes;
    private BigDecimal totalBasePrice;

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class JourneyLeg {
        private Train train;
        private Station boardingStation;
        private Station alightingStation;
        private LocalTime departureTime;
        private LocalTime arrivalTime;
        private int durationMinutes;
        private BigDecimal price;
        private int availableSeats;
        private BigDecimal dynamicPrice;
    }
}
