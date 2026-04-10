package org.example.hotelservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateHotelRequest(

        @Schema(description = "Hotel name", required = true, example = "DoubleTree by Hilton Minsk")
        @NotBlank(message = "Hotel name is required")
        String name,

        @Schema(description = "Hotel description", example = "Luxury hotel in city center")
        String description,

        @Schema(description = "Hotel brand", required = true, example = "Hilton")
        @NotBlank(message = "Brand is required")
        String brand,

        @Schema(description = "Hotel address", required = true)
        @NotNull(message = "Address is required")
        @Valid
        AddressDto address,

        @Schema(description = "Contact information", required = true)
        @NotNull(message = "Contacts are required")
        @Valid
        ContactsDto contacts,

        @Schema(description = "Check-in/Check-out times", required = true)
        @NotNull(message = "Arrival time is required")
        @Valid
        ArrivalTimeDto arrivalTime
) {}
