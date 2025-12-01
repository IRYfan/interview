package com.example.genesys.interview.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.genesys.interview.dto.GlobalAvgMetricResponse;
import com.example.genesys.interview.dto.RegisterReadingRequest;
import com.example.genesys.interview.dto.SensorAvgMetricResponse;
import com.example.genesys.interview.exception.InvalidDateRangeException;
import com.example.genesys.interview.service.SensorReadingService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class SensorReadingController {

    private static final Logger log = LoggerFactory.getLogger(SensorReadingController.class);

    private final SensorReadingService service;

    public SensorReadingController(SensorReadingService service) {
        this.service = service;
    }

    @PostMapping("/readings")
    public ResponseEntity<Void> registerReading(@Valid @RequestBody RegisterReadingRequest req) {
        log.info("Registering reading for sensor {} at {}", req.getSensorId(), req.getRecordedAt());
        service.save(req);
        log.debug("Successfully saved reading for sensor {}", req.getSensorId());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/metrics/average")
    public ResponseEntity<GlobalAvgMetricResponse> averageAcrossSensors(
            @RequestParam String metric,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {

        log.info("Query average {} for all sensors from {} to {}", metric, from, to);
        validateDateRange(from, to);

        BigDecimal avg = service.getAverage(metric, from, to);
        log.debug("Average {} = {}", metric, avg);

        return ResponseEntity.ok(new GlobalAvgMetricResponse(metric, from, to, avg));
    }

    @GetMapping("/sensors/{sensorId}/metrics/average")
    public ResponseEntity<SensorAvgMetricResponse> averageForSensor(
            @PathVariable UUID sensorId,
            @RequestParam String metric,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {

        log.info("Query average {} for sensor {} from {} to {}", metric, sensorId, from, to);
        validateDateRange(from, to);

        BigDecimal avg = service.getAverageForSensor(sensorId, metric, from, to);
        log.debug("Average {} for sensor {} = {}", metric, sensorId, avg);

        return ResponseEntity.ok(new SensorAvgMetricResponse(sensorId, metric, from, to, avg));
    }

    private void validateDateRange(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new InvalidDateRangeException(from, to);
        }
    }

}
