package com.trainticket.dto;

import javax.validation.constraints.*;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BookingRequest {

    @NotBlank(message = "Full name is required")
    private String fullName;

    @Email(message = "Valid email is required")
    @NotBlank(message = "Email is required")
    private String email;

    @NotNull(message = "Train is required")
    private Long trainId;

    @NotNull(message = "Origin station is required")
    private Long originStationId;

    @NotNull(message = "Destination station is required")
    private Long destinationStationId;

    @Min(value = 1, message = "At least 1 ticket required")
    @Max(value = 10, message = "Maximum 10 tickets per booking")
    private int numberOfTickets;

    @NotNull(message = "Travel date is required")
    @FutureOrPresent(message = "Travel date must be today or in the future")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate travelDate;
}
