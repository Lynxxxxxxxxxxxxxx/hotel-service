package org.example.hotelservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;

public record ArrivalTimeDto(

        @Schema(description = "Check-in time", example = "14:00")
        @NotNull(message = "Check-in time is required")
        LocalTime checkIn,

        @Schema(description = "Check-out time", example = "12:00")
        LocalTime checkOut
) {}