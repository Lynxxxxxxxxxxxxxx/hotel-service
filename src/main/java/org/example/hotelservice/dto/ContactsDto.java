package org.example.hotelservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ContactsDto(
        @Schema(description = "Phone number", example = "+375 17 309-80-00")
        @NotBlank(message = "Phone is required")
        String phone,

        @Schema(description = "Email address", example = "info@hilton.com")
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email
) {}
