package com.example.genesys.interview.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterReadingRequest {
    @NotNull
    private UUID sensorId;

    @NotNull
    private LocalDate recordedAt;

    private BigDecimal temperature;
    private BigDecimal humidity;
    private BigDecimal pressure;
}
