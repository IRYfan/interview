package com.example.weatherapi.interview.service;

import com.example.weatherapi.interview.dto.RegisterReadingRequest;
import com.example.weatherapi.interview.entity.HumidityReading;
import com.example.weatherapi.interview.entity.PressureReading;
import com.example.weatherapi.interview.entity.Sensor;
import com.example.weatherapi.interview.entity.TemperatureReading;
import com.example.weatherapi.interview.exception.InvalidMetricException;
import com.example.weatherapi.interview.repository.HumidityReadingRepository;
import com.example.weatherapi.interview.repository.PressureReadingRepository;
import com.example.weatherapi.interview.repository.SensorRepository;
import com.example.weatherapi.interview.repository.TemperatureReadingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SensorReadingServiceTest {

    @Mock
    private SensorRepository sensorRepository;

    @Mock
    private TemperatureReadingRepository temperatureRepository;

    @Mock
    private HumidityReadingRepository humidityRepository;

    @Mock
    private PressureReadingRepository pressureRepository;

    @InjectMocks
    private SensorReadingService service;

    private UUID sensorId;
    private Sensor sensor;

    @BeforeEach
    void setUp() {
        sensorId = UUID.randomUUID();
        sensor = Sensor.builder()
                .id(sensorId)
                .createdAt(Instant.now())
                .build();
    }

    @Test
    void save_shouldCreateNewSensorIfNotExists() {
        RegisterReadingRequest request = new RegisterReadingRequest(
                sensorId,
                LocalDate.parse("2024-01-15"),
                new BigDecimal("22.5"),
                new BigDecimal("65.0"),
                new BigDecimal("1013.25"));

        when(sensorRepository.findById(sensorId)).thenReturn(Optional.empty());
        when(sensorRepository.save(any(Sensor.class))).thenReturn(sensor);
        when(temperatureRepository.save(any(TemperatureReading.class))).thenReturn(null);
        when(humidityRepository.save(any(HumidityReading.class))).thenReturn(null);
        when(pressureRepository.save(any(PressureReading.class))).thenReturn(null);

        service.save(request);

        verify(sensorRepository, times(1)).findById(sensorId);
        verify(sensorRepository, times(1)).save(any(Sensor.class));
        verify(temperatureRepository, times(1)).save(any(TemperatureReading.class));
        verify(humidityRepository, times(1)).save(any(HumidityReading.class));
        verify(pressureRepository, times(1)).save(any(PressureReading.class));
    }

    @Test
    void save_shouldUseExistingSensor() {
        RegisterReadingRequest request = new RegisterReadingRequest(
                sensorId,
                LocalDate.parse("2024-01-15"),
                new BigDecimal("22.5"),
                null,
                null);

        when(sensorRepository.findById(sensorId)).thenReturn(Optional.of(sensor));
        when(temperatureRepository.save(any(TemperatureReading.class))).thenReturn(null);

        service.save(request);

        verify(sensorRepository, times(1)).findById(sensorId);
        verify(sensorRepository, never()).save(any(Sensor.class));
        verify(temperatureRepository, times(1)).save(any(TemperatureReading.class));
        verify(humidityRepository, never()).save(any(HumidityReading.class));
        verify(pressureRepository, never()).save(any(PressureReading.class));
    }

    @Test
    void save_shouldOnlySaveProvidedMetrics() {
        RegisterReadingRequest request = new RegisterReadingRequest(
                sensorId,
                LocalDate.parse("2024-01-15"),
                new BigDecimal("22.5"),
                new BigDecimal("65.0"),
                null);

        when(sensorRepository.findById(sensorId)).thenReturn(Optional.of(sensor));
        when(temperatureRepository.save(any(TemperatureReading.class))).thenReturn(null);
        when(humidityRepository.save(any(HumidityReading.class))).thenReturn(null);

        service.save(request);

        verify(temperatureRepository, times(1)).save(any(TemperatureReading.class));
        verify(humidityRepository, times(1)).save(any(HumidityReading.class));
        verify(pressureRepository, never()).save(any(PressureReading.class));
    }

    @Test
    void getAverage_temperatureMetric_shouldReturnAverage() {
        LocalDate from = LocalDate.parse("2024-01-01");
        LocalDate to = LocalDate.parse("2024-01-31");
        BigDecimal expectedAvg = new BigDecimal("23.45");

        when(temperatureRepository.avgValueBetween(any(Instant.class), any(Instant.class))).thenReturn(expectedAvg);

        BigDecimal result = service.getAverage("temperature", from, to);

        assertEquals(expectedAvg, result);
        verify(temperatureRepository, times(1)).avgValueBetween(any(Instant.class), any(Instant.class));
    }

    @Test
    void getAverage_humidityMetric_shouldReturnAverage() {
        LocalDate from = LocalDate.parse("2024-01-01");
        LocalDate to = LocalDate.parse("2024-01-31");
        BigDecimal expectedAvg = new BigDecimal("68.32");

        when(humidityRepository.avgValueBetween(any(Instant.class), any(Instant.class))).thenReturn(expectedAvg);

        BigDecimal result = service.getAverage("humidity", from, to);

        assertEquals(expectedAvg, result);
        verify(humidityRepository, times(1)).avgValueBetween(any(Instant.class), any(Instant.class));
    }

    @Test
    void getAverage_pressureMetric_shouldReturnAverage() {
        LocalDate from = LocalDate.parse("2024-01-01");
        LocalDate to = LocalDate.parse("2024-01-31");
        BigDecimal expectedAvg = new BigDecimal("1013.25");

        when(pressureRepository.avgValueBetween(any(Instant.class), any(Instant.class))).thenReturn(expectedAvg);

        BigDecimal result = service.getAverage("pressure", from, to);

        assertEquals(expectedAvg, result);
        verify(pressureRepository, times(1)).avgValueBetween(any(Instant.class), any(Instant.class));
    }

    @Test
    void getAverage_unknownMetric_shouldThrowException() {
        LocalDate from = LocalDate.parse("2024-01-01");
        LocalDate to = LocalDate.parse("2024-01-31");

        assertThrows(InvalidMetricException.class, () -> {
            service.getAverage("unknown", from, to);
        });
    }

    @Test
    void getAverage_nullResult_shouldReturnZero() {
        LocalDate from = LocalDate.parse("2024-01-01");
        LocalDate to = LocalDate.parse("2024-01-31");

        when(temperatureRepository.avgValueBetween(any(Instant.class), any(Instant.class))).thenReturn(null);

        BigDecimal result = service.getAverage("temperature", from, to);

        assertEquals(BigDecimal.ZERO, result);
    }

    @Test
    void getAverageForSensor_shouldReturnAverage() {
        LocalDate from = LocalDate.parse("2024-01-01");
        LocalDate to = LocalDate.parse("2024-01-31");
        BigDecimal expectedAvg = new BigDecimal("22.15");

        when(temperatureRepository.avgValueForSensor(any(UUID.class), any(Instant.class), any(Instant.class)))
                .thenReturn(expectedAvg);

        BigDecimal result = service.getAverageForSensor(sensorId, "temperature", from, to);

        assertEquals(expectedAvg, result);
        verify(temperatureRepository, times(1)).avgValueForSensor(any(UUID.class), any(Instant.class),
                any(Instant.class));
    }

    @Test
    void getAverageForSensor_unknownMetric_shouldThrowException() {
        LocalDate from = LocalDate.parse("2024-01-01");
        LocalDate to = LocalDate.parse("2024-01-31");

        assertThrows(InvalidMetricException.class, () -> {
            service.getAverageForSensor(sensorId, "unknown", from, to);
        });
    }
}
