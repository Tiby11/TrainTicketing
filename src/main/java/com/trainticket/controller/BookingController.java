package com.trainticket.controller;

import com.trainticket.dto.BookingRequest;
import com.trainticket.exception.OverbookingException;
import com.trainticket.model.Booking;
import com.trainticket.service.*;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/booking")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;
    private final TrainService trainService;
    private final StationService stationService;
    private final DynamicPricingService dynamicPricingService;

    @GetMapping("/new")
    public String newBookingForm(
            @RequestParam(required = false) Long trainId,
            @RequestParam(required = false) Long originId,
            @RequestParam(required = false) Long destId,
            Model model) {

        BookingRequest request = new BookingRequest();
        request.setTravelDate(LocalDate.now().plusDays(1));
        request.setNumberOfTickets(1);

        if (trainId != null) {
            request.setTrainId(trainId);
            var train = trainService.getById(trainId);
            int available = dynamicPricingService.getAvailableSeats(trainId, train.getTotalSeats());
            var effectivePrice = dynamicPricingService.getEffectivePrice(trainId, train.getTotalSeats(), train.getBasePrice());
            boolean surcharge = dynamicPricingService.isSurchargeActive(trainId, train.getTotalSeats());
            model.addAttribute("selectedTrain", train);
            model.addAttribute("availableSeats", available);
            model.addAttribute("effectivePrice", effectivePrice);
            model.addAttribute("surchargeActive", surcharge);
        }
        if (originId != null) request.setOriginStationId(originId);
        if (destId != null) request.setDestinationStationId(destId);

        model.addAttribute("bookingRequest", request);
        model.addAttribute("trains", trainService.getAllTrains());
        model.addAttribute("stations", stationService.getAll());
        return "booking/form";
    }

    @PostMapping("/submit")
    public String submitBooking(
            @Valid @ModelAttribute("bookingRequest") BookingRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("trains", trainService.getAllTrains());
            model.addAttribute("stations", stationService.getAll());
            if (request.getTrainId() != null) {
                var train = trainService.getById(request.getTrainId());
                model.addAttribute("selectedTrain", train);
                model.addAttribute("availableSeats",
                        dynamicPricingService.getAvailableSeats(request.getTrainId(), train.getTotalSeats()));
                model.addAttribute("effectivePrice",
                        dynamicPricingService.getEffectivePrice(request.getTrainId(), train.getTotalSeats(), train.getBasePrice()));
            }
            return "booking/form";
        }

        try {
            Booking booking = bookingService.bookTickets(request);
            redirectAttributes.addFlashAttribute("successBooking", booking);
            return "redirect:/booking/confirmation/" + booking.getBookingReference();
        } catch (OverbookingException ex) {
            model.addAttribute("bookingError", ex.getMessage());
            model.addAttribute("trains", trainService.getAllTrains());
            model.addAttribute("stations", stationService.getAll());
            return "booking/form";
        }
    }

    @GetMapping("/confirmation/{reference}")
    public String confirmation(@PathVariable String reference, Model model) {
        Booking booking = bookingService.getBookingByReference(reference);
        model.addAttribute("booking", booking);
        return "booking/confirmation";
    }

    @GetMapping("/lookup")
    public String lookupForm() {
        return "booking/lookup";
    }

    @GetMapping("/lookup/result")
    public String lookupResult(@RequestParam String email, Model model) {
        var bookings = bookingService.getBookingsByEmail(email);
        model.addAttribute("bookings", bookings);
        model.addAttribute("email", email);
        return "booking/my-bookings";
    }
}
