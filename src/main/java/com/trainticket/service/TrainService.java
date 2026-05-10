package com.trainticket.service;

import com.trainticket.exception.ResourceNotFoundException;
import com.trainticket.model.Booking;
import com.trainticket.model.Train;
import com.trainticket.repository.BookingRepository;
import com.trainticket.repository.TrainRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class TrainService {

    private final TrainRepository trainRepository;
    private final BookingRepository bookingRepository;
    private final NotificationService notificationService;

    @Transactional(readOnly = true)
    public List<Train> getAllTrains() {
        return trainRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Train getById(Long id) {
        return trainRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Train", id));
    }

    @Transactional
    public Train save(Train train) {
        return trainRepository.save(train);
    }

    @Transactional
    public Train create(String trainNumber, String name, int totalSeats, BigDecimal basePrice) {
        if (trainRepository.existsByTrainNumberIgnoreCase(trainNumber)) {
            throw new IllegalArgumentException("Train number already exists: " + trainNumber);
        }
        Train train = Train.builder()
                .trainNumber(trainNumber)
                .name(name)
                .totalSeats(totalSeats)
                .basePrice(basePrice)
                .build();
        return trainRepository.save(train);
    }

    @Transactional
    public Train update(Long id, String trainNumber, String name, int totalSeats, BigDecimal basePrice) {
        Train train = getById(id);
        train.setTrainNumber(trainNumber);
        train.setName(name);
        train.setTotalSeats(totalSeats);
        train.setBasePrice(basePrice);
        return trainRepository.save(train);
    }

    @Transactional
    public void delete(Long id) {
        Train train = getById(id);
        trainRepository.delete(train);
    }

    /**
     * Sets a delay on a train and sends async notifications to all passengers.
     */
    @Transactional
    public void setDelay(Long trainId, int delayMinutes) {
        Train train = getById(trainId);
        train.setDelayMinutes(delayMinutes);
        trainRepository.save(train);

        if (delayMinutes > 0) {
            List<Booking> affected = bookingRepository.findConfirmedBookingsWithUsersByTrain(trainId);
            log.info("Train {} delayed {}min — notifying {} passenger(s)",
                    train.getTrainNumber(), delayMinutes, affected.size());
            notificationService.sendDelayNotifications(train, affected, delayMinutes);
        } else {
            log.info("Delay cleared for train {}", train.getTrainNumber());
        }
    }
}
