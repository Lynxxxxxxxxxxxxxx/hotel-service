package org.example.hotelservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record CreateHotelResponse(

        @Schema(description = "Created hotel ID", example = "1")
        Long id,

        @Schema(description = "Hotel name", example = "DoubleTree by Hilton Minsk")
        String name,

        @Schema(description = "Hotel description", example = "Luxury hotel in city center")
        String description,

        @Schema(description = "Full address", example = "9 Pobediteley Avenue, Minsk, 220004, Belarus")
        String address,

        @Schema(description = "Phone number", example = "+375 17 309-80-00")
        String phone
) {}
