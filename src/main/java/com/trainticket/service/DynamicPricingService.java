package com.trainticket.service;

import com.trainticket.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Problem 2 — Dynamic Pricing Engine.
 *
 * Automatically applies a 15% surcharge when available seat capacity
 * drops below 20% of total seats.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class DynamicPricingService {

    private final BookingRepository bookingRepository;

    @Value("${app.dynamic-pricing.threshold:0.20}")
    private double capacityThreshold;

    @Value("${app.dynamic-pricing.surcharge-multiplier:1.15}")
    private double surchargeMultiplier;

    public BigDecimal getEffectivePrice(Long trainId, int totalSeats, BigDecimal basePrice) {
        int confirmedTickets = bookingRepository.countConfirmedTicketsForTrain(trainId);
        int availableSeats = totalSeats - confirmedTickets;
        double availabilityRatio = (double) availableSeats / totalSeats;

        if (availabilityRatio < capacityThreshold) {
            BigDecimal dynamicPrice = basePrice
                    .multiply(BigDecimal.valueOf(surchargeMultiplier))
                    .setScale(2, RoundingMode.HALF_UP);

            log.info("[DynamicPricing] Train ID={} availability {}% < {}% threshold — price {} -> {} RON (+15%)",
                    trainId,
                    String.format("%.0f", availabilityRatio * 100),
                    (int)(capacityThreshold * 100),
                    basePrice,
                    dynamicPrice);

            return dynamicPrice;
        }

        return basePrice;
    }

    public int getAvailableSeats(Long trainId, int totalSeats) {
        int confirmed = bookingRepository.countConfirmedTicketsForTrain(trainId);
        return Math.max(0, totalSeats - confirmed);
    }

    public double getOccupancyPercent(Long trainId, int totalSeats) {
        int confirmed = bookingRepository.countConfirmedTicketsForTrain(trainId);
        return Math.min(100.0, (confirmed * 100.0) / totalSeats);
    }

    public boolean isSurchargeActive(Long trainId, int totalSeats) {
        int confirmed = bookingRepository.countConfirmedTicketsForTrain(trainId);
        double availabilityRatio = (double)(totalSeats - confirmed) / totalSeats;
        return availabilityRatio < capacityThreshold;
    }
}
