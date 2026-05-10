package com.trainticket.repository;

import com.trainticket.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByBookingReference(String bookingReference);

    List<Booking> findByUserId(Long userId);

    List<Booking> findByTrainId(Long trainId);

    @Query("SELECT COALESCE(SUM(b.numberOfTickets), 0) FROM Booking b " +
           "WHERE b.train.id = :trainId AND b.status = 'CONFIRMED'")
    int countConfirmedTicketsForTrain(@Param("trainId") Long trainId);

    @Query("SELECT b FROM Booking b WHERE b.train.id = :trainId AND b.status = 'CONFIRMED'")
    List<Booking> findConfirmedBookingsByTrain(@Param("trainId") Long trainId);

    @Query("SELECT b FROM Booking b JOIN FETCH b.user JOIN FETCH b.train " +
           "WHERE b.train.id = :trainId AND b.status = 'CONFIRMED'")
    List<Booking> findConfirmedBookingsWithUsersByTrain(@Param("trainId") Long trainId);

    List<Booking> findByUserEmailIgnoreCase(String email);
}
