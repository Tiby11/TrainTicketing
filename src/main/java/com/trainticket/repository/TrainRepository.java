package com.trainticket.repository;

import com.trainticket.model.Train;
import javax.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TrainRepository extends JpaRepository<Train, Long> {

    Optional<Train> findByTrainNumberIgnoreCase(String trainNumber);

    /**
     * Pessimistic write lock — used during booking to prevent concurrent overbooking.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM Train t WHERE t.id = :id")
    Optional<Train> findByIdWithLock(@Param("id") Long id);

    List<Train> findByDelayMinutesGreaterThan(int minutes);

    @Query("SELECT t FROM Train t WHERE t.delayMinutes > 0")
    List<Train> findDelayedTrains();

    boolean existsByTrainNumberIgnoreCase(String trainNumber);
}
