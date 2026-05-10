package com.trainticket.service;

import com.trainticket.exception.ResourceNotFoundException;
import com.trainticket.model.*;
import com.trainticket.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class StationService {

    private final StationRepository stationRepository;

    public List<Station> getAll() { return stationRepository.findAll(); }

    public Station getById(Long id) {
        return stationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Station", id));
    }

    @Transactional
    public Station create(String name, String city, String code) {
        Station s = Station.builder().name(name).city(city).code(code.toUpperCase()).build();
        return stationRepository.save(s);
    }

    @Transactional
    public Station update(Long id, String name, String city, String code) {
        Station s = getById(id);
        s.setName(name);
        s.setCity(city);
        s.setCode(code.toUpperCase());
        return stationRepository.save(s);
    }

    @Transactional
    public void delete(Long id) {
        stationRepository.deleteById(id);
    }
}
