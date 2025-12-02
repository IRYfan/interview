package com.example.weatherapi.interview.service;

import com.example.weatherapi.interview.dto.RegisterReadingRequest;
import com.example.weatherapi.interview.entity.HumidityReading;
import com.example.weatherapi.interview.entity.PressureReading;
import com.example.weatherapi.interview.entity.Sensor;
import com.example.weatherapi.interview.entity.TemperatureReading;
import com.example.weatherapi.interview.exception.InvalidMetricException;
import com.example.weatherapi.interview.model.MetricType;
import com.example.weatherapi.interview.repository.HumidityReadingRepository;
import com.example.weatherapi.interview.repository.PressureReadingRepository;
import com.example.weatherapi.interview.repository.SensorRepository;
import com.example.weatherapi.interview.repository.TemperatureReadingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

@Service
public class SensorReadingService {

    private static final Logger log = LoggerFactory.getLogger(SensorReadingService.class);

    private final SensorRepository sensorRepository;
    private final TemperatureReadingRepository temperatureRepository;
    private final HumidityReadingRepository humidityRepository;
    private final PressureReadingRepository pressureRepository;

    public SensorReadingService(SensorRepository sensorRepository, TemperatureReadingRepository temperatureRepository, HumidityReadingRepository humidityRepository, PressureReadingRepository pressureRepository) {
        this.sensorRepository = sensorRepository;
        this.temperatureRepository = temperatureRepository;
        this.humidityRepository = humidityRepository;
        this.pressureRepository = pressureRepository;
    }

    @Transactional
    public void save(RegisterReadingRequest req) {
        UUID sensorId = req.getSensorId();

        Sensor sensor = sensorRepository.findById(sensorId).orElseGet(() -> {
            log.info("Creating new sensor with id {}", sensorId);
            Sensor s = Sensor.builder().id(sensorId).build();
            return sensorRepository.save(s);
        });

        // Convert LocalDate to Instant at start of day UTC
        Instant recordedAt = req.getRecordedAt().atStartOfDay(ZoneOffset.UTC).toInstant();

        if (req.getTemperature() != null) {
            temperatureRepository.save(TemperatureReading.builder().sensor(sensor).recordedAt(recordedAt).value(req.getTemperature()).build());
            log.debug("Saved temperature {} for sensor {}", req.getTemperature(), sensorId);
        }

        if (req.getHumidity() != null) {
            humidityRepository.save(HumidityReading.builder().sensor(sensor).recordedAt(recordedAt).value(req.getHumidity()).build());
            log.debug("Saved humidity {} for sensor {}", req.getHumidity(), sensorId);
        }

        if (req.getPressure() != null) {
            pressureRepository.save(PressureReading.builder().sensor(sensor).recordedAt(recordedAt).value(req.getPressure()).build());
            log.debug("Saved pressure {} for sensor {}", req.getPressure(), sensorId);
        }
    }

    public BigDecimal getAverage(String metric, LocalDate from, LocalDate to) {
        MetricType metricType = MetricType.fromString(metric);
        if (metricType == null) {
            throw new InvalidMetricException(metric);
        }

        // Convert LocalDate to Instant at UTC boundaries (inclusive of 'to' date)
        Instant fromInstant = from.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant toInstant = to.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();

        log.debug("Computing average {} from {} to {}", metric, fromInstant, toInstant);

        Object repository = getRepositoryForMetric(metricType);
        BigDecimal result = metricType.getAllSensorsAvgFunction(repository).apply(fromInstant, toInstant);
        return Optional.ofNullable(result).orElse(BigDecimal.ZERO);
    }

    public BigDecimal getAverageForSensor(UUID sensorId, String metric, LocalDate from, LocalDate to) {
        MetricType metricType = MetricType.fromString(metric);
        if (metricType == null) {
            throw new InvalidMetricException(metric);
        }

        // Convert LocalDate to Instant at UTC boundaries (inclusive of 'to' date)
        Instant fromInstant = from.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant toInstant = to.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();

        log.debug("Computing average {} for sensor {} from {} to {}", metric, sensorId, fromInstant, toInstant);

        Object repository = getRepositoryForMetric(metricType);
        BigDecimal result = metricType.getSensorAvgFunction(repository).apply(sensorId, fromInstant, toInstant);
        return Optional.ofNullable(result).orElse(BigDecimal.ZERO);
    }

    /**
     * Helper method to get the appropriate repository for a given metric type.
     * This centralizes repository selection logic.
     */
    private Object getRepositoryForMetric(MetricType metricType) {
        return switch (metricType) {
            case TEMPERATURE -> temperatureRepository;
            case HUMIDITY -> humidityRepository;
            case PRESSURE -> pressureRepository;
        };
    }

}
