package com.trainticket.service;

import com.trainticket.model.Booking;
import com.trainticket.model.Train;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Asynchronous notification service.
 * Uses structured logging to simulate email dispatch without
 * blocking the main HTTP request thread.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class NotificationService {

    @Async
    public void sendBookingConfirmation(Booking booking) {
        try {
            Thread.sleep(500);
            log.info("\n╔══════════════════════════════════════════════╗"
                    + "\n║       BOOKING CONFIRMATION EMAIL (MOCK)      ║"
                    + "\n╠══════════════════════════════════════════════╣"
                    + "\n║ TO      : " + booking.getUser().getEmail()
                    + "\n║ REF     : " + booking.getBookingReference()
                    + "\n║ TRAIN   : " + booking.getTrain().getName() + " (" + booking.getTrain().getTrainNumber() + ")"
                    + "\n║ FROM    : " + booking.getOriginStation().getName()
                    + "\n║ TO      : " + booking.getDestinationStation().getName()
                    + "\n║ DATE    : " + booking.getTravelDate()
                    + "\n║ TICKETS : " + booking.getNumberOfTickets()
                    + "\n║ TOTAL   : " + booking.getTotalPrice() + " RON"
                    + "\n╚══════════════════════════════════════════════╝");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Notification interrupted for booking {}", booking.getBookingReference());
        }
    }

    @Async
    public void sendDelayNotifications(Train train, List<Booking> affectedBookings, int delayMinutes) {
        log.info("Dispatching delay notifications for train {} — {} passenger(s) affected",
                train.getTrainNumber(), affectedBookings.size());
        for (Booking booking : affectedBookings) {
            try {
                Thread.sleep(100);
                log.info("\n╔══════════════════════════════════════════════╗"
                        + "\n║         DELAY NOTIFICATION EMAIL (MOCK)      ║"
                        + "\n╠══════════════════════════════════════════════╣"
                        + "\n║ TO      : " + booking.getUser().getEmail()
                        + "\n║ SUBJECT : Delay Notice – Train " + train.getTrainNumber()
                        + "\n║ Dear " + booking.getUser().getFullName() + ","
                        + "\n║ Train " + train.getName() + " (" + train.getTrainNumber() + ")"
                        + "\n║ is delayed by " + delayMinutes + " minute(s)."
                        + "\n║ Your booking " + booking.getBookingReference() + " is still valid."
                        + "\n╚══════════════════════════════════════════════╝");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("Delay notification interrupted for booking {}", booking.getBookingReference());
            }
        }
        log.info("All delay notifications dispatched for train {}", train.getTrainNumber());
    }
}
