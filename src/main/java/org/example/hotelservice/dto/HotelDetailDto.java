package org.example.hotelservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record HotelDetailDto(

        @Schema(description = "Hotel ID", example = "1")
        Long id,

        @Schema(description = "Hotel name", example = "DoubleTree by Hilton Minsk")
        @NotBlank(message = "Hotel name is required")
        String name,

        @Schema(description = "Hotel description", example = "Luxury hotel in city center")
        String description,

        @Schema(description = "Hotel brand", example = "Hilton")
        @NotBlank(message = "Brand is required")
        String brand,

        @Schema(description = "Hotel address")
        @NotNull(message = "Address is required")
        @Valid
        AddressDto address,

        @Schema(description = "Contact information")
        @NotNull(message = "Contacts are required")
        @Valid
        ContactsDto contacts,

        @Schema(description = "Check-in/Check-out times")
        @NotNull(message = "Arrival time is required")
        @Valid
        ArrivalTimeDto arrivalTime,

        @Schema(description = "List of amenities", example = "[\"Free WiFi\", \"Parking\", \"Pool\"]")
        Set<String> amenities
) {}
