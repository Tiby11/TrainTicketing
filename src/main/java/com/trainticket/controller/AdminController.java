package com.trainticket.controller;

import com.trainticket.model.*;
import com.trainticket.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final TrainService trainService;
    private final StationService stationService;
    private final RouteService routeService;
    private final BookingService bookingService;
    private final DynamicPricingService dynamicPricingService;


    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("trains", trainService.getAllTrains());
        model.addAttribute("stations", stationService.getAll());
        model.addAttribute("routes", routeService.getAll());
        model.addAttribute("bookings", bookingService.getAllBookings());
        model.addAttribute("dynamicPricingService", dynamicPricingService);
        return "admin/dashboard";
    }


    @GetMapping("/trains")
    public String trains(Model model) {
        model.addAttribute("trains", trainService.getAllTrains());
        model.addAttribute("dynamicPricingService", dynamicPricingService);
        return "admin/trains";
    }

    @PostMapping("/trains/create")
    public String createTrain(
            @RequestParam String trainNumber,
            @RequestParam String name,
            @RequestParam int totalSeats,
            @RequestParam BigDecimal basePrice,
            RedirectAttributes ra) {
        try {
            trainService.create(trainNumber, name, totalSeats, basePrice);
            ra.addFlashAttribute("success", "Train '" + name + "' created successfully.");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/trains";
    }

    @PostMapping("/trains/{id}/update")
    public String updateTrain(
            @PathVariable Long id,
            @RequestParam String trainNumber,
            @RequestParam String name,
            @RequestParam int totalSeats,
            @RequestParam BigDecimal basePrice,
            RedirectAttributes ra) {
        try {
            trainService.update(id, trainNumber, name, totalSeats, basePrice);
            ra.addFlashAttribute("success", "Train updated.");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/trains";
    }

    @PostMapping("/trains/{id}/delete")
    public String deleteTrain(@PathVariable Long id, RedirectAttributes ra) {
        try {
            trainService.delete(id);
            ra.addFlashAttribute("success", "Train deleted.");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", "Cannot delete train: " + ex.getMessage());
        }
        return "redirect:/admin/trains";
    }

    @PostMapping("/trains/{id}/delay")
    public String setDelay(
            @PathVariable Long id,
            @RequestParam int delayMinutes,
            RedirectAttributes ra) {
        try {
            trainService.setDelay(id, delayMinutes);
            if (delayMinutes > 0) {
                ra.addFlashAttribute("success",
                        "Delay of " + delayMinutes + " min set. Passengers notified asynchronously.");
            } else {
                ra.addFlashAttribute("success", "Delay cleared.");
            }
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/trains";
    }


    @GetMapping("/stations")
    public String stations(Model model) {
        model.addAttribute("stations", stationService.getAll());
        return "admin/stations";
    }

    @PostMapping("/stations/create")
    public String createStation(
            @RequestParam String name,
            @RequestParam String city,
            @RequestParam String code,
            RedirectAttributes ra) {
        try {
            stationService.create(name, city, code);
            ra.addFlashAttribute("success", "Station '" + name + "' created.");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/stations";
    }

    @PostMapping("/stations/{id}/update")
    public String updateStation(
            @PathVariable Long id,
            @RequestParam String name,
            @RequestParam String city,
            @RequestParam String code,
            RedirectAttributes ra) {
        try {
            stationService.update(id, name, city, code);
            ra.addFlashAttribute("success", "Station updated.");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/stations";
    }

    @PostMapping("/stations/{id}/delete")
    public String deleteStation(@PathVariable Long id, RedirectAttributes ra) {
        try {
            stationService.delete(id);
            ra.addFlashAttribute("success", "Station deleted.");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", "Cannot delete station: " + ex.getMessage());
        }
        return "redirect:/admin/stations";
    }


    @GetMapping("/routes")
    public String routes(Model model) {
        model.addAttribute("routes", routeService.getAll());
        model.addAttribute("stations", stationService.getAll());
        model.addAttribute("trains", trainService.getAllTrains());
        model.addAttribute("schedules", routeService.getAllSchedules());
        return "admin/routes";
    }

    @PostMapping("/routes/create")
    public String createRoute(
            @RequestParam String name,
            @RequestParam(required = false) String description,
            RedirectAttributes ra) {
        try {
            routeService.createRoute(name, description != null ? description : "");
            ra.addFlashAttribute("success", "Route '" + name + "' created.");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/routes";
    }

    @PostMapping("/routes/{id}/update")
    public String updateRoute(
            @PathVariable Long id,
            @RequestParam String name,
            @RequestParam(required = false) String description,
            RedirectAttributes ra) {
        try {
            routeService.updateRoute(id, name, description != null ? description : "");
            ra.addFlashAttribute("success", "Route updated.");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/routes";
    }

    @PostMapping("/routes/{id}/delete")
    public String deleteRoute(@PathVariable Long id, RedirectAttributes ra) {
        try {
            routeService.deleteRoute(id);
            ra.addFlashAttribute("success", "Route deleted.");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", "Cannot delete route: " + ex.getMessage());
        }
        return "redirect:/admin/routes";
    }

    @PostMapping("/routes/{id}/stations")
    public String setRouteStations(
            @PathVariable Long id,
            @RequestParam String stationIds,
            @RequestParam String minuteOffsets,
            RedirectAttributes ra) {
        try {
            List<Long> ids = Arrays.stream(stationIds.split(","))
                    .map(String::trim).map(Long::parseLong).collect(Collectors.toList());
            List<Integer> offsets = Arrays.stream(minuteOffsets.split(","))
                    .map(String::trim).map(Integer::parseInt).collect(Collectors.toList());
            routeService.setRouteStations(id, ids, offsets);
            ra.addFlashAttribute("success", "Route stations updated.");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", "Error setting stations: " + ex.getMessage());
        }
        return "redirect:/admin/routes";
    }

    @PostMapping("/routes/{id}/schedule")
    public String addSchedule(
            @PathVariable Long id,
            @RequestParam Long trainId,
            @RequestParam @DateTimeFormat(pattern = "HH:mm") LocalTime departureTime,
            @RequestParam(defaultValue = "MON,TUE,WED,THU,FRI,SAT,SUN") String operatingDays,
            RedirectAttributes ra) {
        try {
            routeService.addSchedule(id, trainId, departureTime, operatingDays);
            ra.addFlashAttribute("success", "Schedule added.");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/routes";
    }

    @PostMapping("/schedules/{id}/delete")
    public String deleteSchedule(@PathVariable Long id, RedirectAttributes ra) {
        try {
            routeService.deleteSchedule(id);
            ra.addFlashAttribute("success", "Schedule removed.");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/routes";
    }


    @GetMapping("/bookings")
    public String allBookings(
            @RequestParam(required = false) Long trainId,
            Model model) {
        if (trainId != null) {
            model.addAttribute("bookings", bookingService.getBookingsByTrain(trainId));
            model.addAttribute("selectedTrain", trainService.getById(trainId));
        } else {
            model.addAttribute("bookings", bookingService.getAllBookings());
        }
        model.addAttribute("trains", trainService.getAllTrains());
        model.addAttribute("selectedTrainId", trainId);
        return "admin/bookings";
    }
}
