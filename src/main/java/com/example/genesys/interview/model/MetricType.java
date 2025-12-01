package com.example.genesys.interview.model;

import com.example.genesys.interview.repository.HumidityReadingRepository;
import com.example.genesys.interview.repository.PressureReadingRepository;
import com.example.genesys.interview.repository.TemperatureReadingRepository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * Centralized enum for all supported weather metrics.
 * Provides type-safe metric handling and makes adding new metrics
 * straightforward.
 */
public enum MetricType {
    TEMPERATURE("temperature",
            repo -> ((TemperatureReadingRepository) repo)::avgValueBetween,
            repo -> (sensorId, from, to) -> ((TemperatureReadingRepository) repo).avgValueForSensor(sensorId, from,
                    to)),

    HUMIDITY("humidity",
            repo -> ((HumidityReadingRepository) repo)::avgValueBetween,
            repo -> (sensorId, from, to) -> ((HumidityReadingRepository) repo).avgValueForSensor(sensorId, from, to)),

    PRESSURE("pressure",
            repo -> ((PressureReadingRepository) repo)::avgValueBetween,
            repo -> (sensorId, from, to) -> ((PressureReadingRepository) repo).avgValueForSensor(sensorId, from, to));

    private final String name;
    private final Function<Object, BiFunction<Instant, Instant, BigDecimal>> allSensorsAvgFunction;
    private final Function<Object, TriFunction<UUID, Instant, Instant, BigDecimal>> sensorAvgFunction;

    MetricType(String name,
            Function<Object, BiFunction<Instant, Instant, BigDecimal>> allSensorsAvgFunction,
            Function<Object, TriFunction<UUID, Instant, Instant, BigDecimal>> sensorAvgFunction) {
        this.name = name;
        this.allSensorsAvgFunction = allSensorsAvgFunction;
        this.sensorAvgFunction = sensorAvgFunction;
    }

    public String getName() {
        return name;
    }

    public BiFunction<Instant, Instant, BigDecimal> getAllSensorsAvgFunction(Object repository) {
        return allSensorsAvgFunction.apply(repository);
    }

    public TriFunction<UUID, Instant, Instant, BigDecimal> getSensorAvgFunction(Object repository) {
        return sensorAvgFunction.apply(repository);
    }

    /**
     * Parse metric name to enum, case-insensitive
     */
    public static MetricType fromString(String name) {
        for (MetricType metric : values()) {
            if (metric.name.equalsIgnoreCase(name)) {
                return metric;
            }
        }
        return null;
    }

    /**
     * Helper functional interface for tri-function (3 parameters)
     */
    @FunctionalInterface
    public interface TriFunction<T, U, V, R> {
        R apply(T t, U u, V v);
    }
}
