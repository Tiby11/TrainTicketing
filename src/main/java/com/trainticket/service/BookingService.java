package com.trainticket.service;

import com.trainticket.dto.BookingRequest;
import com.trainticket.exception.OverbookingException;
import com.trainticket.exception.ResourceNotFoundException;
import com.trainticket.model.*;
import com.trainticket.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
@Slf4j
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final TrainRepository trainRepository;
    private final StationRepository stationRepository;
    private final UserRepository userRepository;
    private final DynamicPricingService dynamicPricingService;
    private final NotificationService notificationService;

    private static final AtomicLong BOOKING_COUNTER = new AtomicLong(1);

    /**
     * Books one or multiple tickets on a train.
     *
     * Concurrency safety is achieved via PESSIMISTIC_WRITE lock on the Train row.
     * This ensures that two concurrent requests for the last available seats
     * cannot both succeed — one will wait at the DB level, then see the
     * updated seat count and throw OverbookingException if necessary.
     */
    @Transactional
    public Booking bookTickets(BookingRequest request) {
        Train train = trainRepository.findByIdWithLock(request.getTrainId())
                .orElseThrow(() -> new ResourceNotFoundException("Train", request.getTrainId()));

        Station origin = stationRepository.findById(request.getOriginStationId())
                .orElseThrow(() -> new ResourceNotFoundException("Station", request.getOriginStationId()));

        Station destination = stationRepository.findById(request.getDestinationStationId())
                .orElseThrow(() -> new ResourceNotFoundException("Station", request.getDestinationStationId()));

        int confirmed = bookingRepository.countConfirmedTicketsForTrain(train.getId());
        int available = train.getTotalSeats() - confirmed;

        log.debug("Booking check: train={} totalSeats={} confirmed={} available={} requested={}",
                train.getTrainNumber(), train.getTotalSeats(), confirmed, available, request.getNumberOfTickets());

        if (available < request.getNumberOfTickets()) {
            throw new OverbookingException(train.getTrainNumber(), request.getNumberOfTickets(), available);
        }

        User user = userRepository.findByEmailIgnoreCase(request.getEmail())
                .orElseGet(() -> userRepository.save(User.builder()
                        .fullName(request.getFullName())
                        .email(request.getEmail())
                        .role(User.Role.CUSTOMER)
                        .build()));

        BigDecimal pricePerTicket = dynamicPricingService.getEffectivePrice(
                train.getId(), train.getTotalSeats(), train.getBasePrice());
        BigDecimal totalPrice = pricePerTicket.multiply(BigDecimal.valueOf(request.getNumberOfTickets()));

        String reference = generateReference(request.getTravelDate());

        Booking booking = Booking.builder()
                .bookingReference(reference)
                .user(user)
                .train(train)
                .originStation(origin)
                .destinationStation(destination)
                .numberOfTickets(request.getNumberOfTickets())
                .pricePerTicket(pricePerTicket)
                .totalPrice(totalPrice)
                .travelDate(request.getTravelDate())
                .status(Booking.Status.CONFIRMED)
                .build();

        Booking saved = bookingRepository.save(booking);
        log.info("Booking CONFIRMED: ref={} user={} train={} tickets={} total={}",
                reference, user.getEmail(), train.getTrainNumber(),
                request.getNumberOfTickets(), totalPrice);

        notificationService.sendBookingConfirmation(saved);

        return saved;
    }

    @Transactional(readOnly = true)
    public List<Booking> getBookingsByTrain(Long trainId) {
        return bookingRepository.findConfirmedBookingsByTrain(trainId);
    }

    @Transactional(readOnly = true)
    public List<Booking> getBookingsByEmail(String email) {
        return bookingRepository.findByUserEmailIgnoreCase(email);
    }

    @Transactional(readOnly = true)
    public Booking getBookingByReference(String reference) {
        return bookingRepository.findByBookingReference(reference)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + reference));
    }

    @Transactional(readOnly = true)
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    private String generateReference(LocalDate travelDate) {
        String dateStr = travelDate.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long seq = BOOKING_COUNTER.getAndIncrement();
        return String.format("TT-%s-%05d", dateStr, seq);
    }
}
