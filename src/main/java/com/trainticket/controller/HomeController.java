package com.trainticket.controller;

import com.trainticket.dto.RouteSearchResult;
import com.trainticket.exception.NoRouteFoundException;
import com.trainticket.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final StationService stationService;
    private final RoutingService routingService;
    private final TrainService trainService;
    private final DynamicPricingService dynamicPricingService;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("stations", stationService.getAll());
        model.addAttribute("trains", trainService.getAllTrains());
        return "index";
    }

    @GetMapping("/search")
    public String searchRoutes(
            @RequestParam Long originId,
            @RequestParam Long destinationId,
            Model model) {

        model.addAttribute("stations", stationService.getAll());
        model.addAttribute("selectedOriginId", originId);
        model.addAttribute("selectedDestId", destinationId);

        try {
            List<RouteSearchResult> results = routingService.findJourneys(originId, destinationId);
            model.addAttribute("results", results);
            model.addAttribute("originStation", stationService.getById(originId));
            model.addAttribute("destStation", stationService.getById(destinationId));
        } catch (NoRouteFoundException ex) {
            model.addAttribute("noRouteError", ex.getMessage());
        } catch (IllegalArgumentException ex) {
            model.addAttribute("noRouteError", ex.getMessage());
        }

        return "search";
    }

    @GetMapping("/trains")
    public String trains(Model model) {
        var allTrains = trainService.getAllTrains();
        model.addAttribute("trains", allTrains);
        model.addAttribute("dynamicPricingService", dynamicPricingService);
        return "trains";
    }
}
