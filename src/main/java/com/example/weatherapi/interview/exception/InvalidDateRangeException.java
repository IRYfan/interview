package com.example.weatherapi.interview.exception;

import java.time.LocalDate;

public class InvalidDateRangeException extends RuntimeException {

    public InvalidDateRangeException(LocalDate from, LocalDate to) {
        super("Invalid date range: 'from' date (" + from + ") must be before or equal to 'to' date (" + to + ")");
    }
}
