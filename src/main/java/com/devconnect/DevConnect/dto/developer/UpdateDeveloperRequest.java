package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;

import java.util.List;

// Full replacement (PUT): the client sends the complete representation.
// Optional fields that are omitted/null are cleared (skills becomes empty).
public record UpdateDeveloperRequest(

        @NotBlank(message = "Name is required and must not be blank")
        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
        String name,

        @NotBlank(message = "Email is required and must not be blank")
        @Email(message = "Email must be a valid email address")
        @Size(max = 100, message = "Email must not exceed 100 characters")
        String email,

        @NotBlank(message = "Phone Number is required and must not be blank")
        @Pattern(
                regexp = "^\\+[1-9]\\d{0,2}-\\d{5,16}$",
                message = "Phone number must follow +<Country Code>-<PhoneNumber> format (e.g., +91-9876543210)"
        )
        String phoneNumber,

        @NotBlank(message = "Bio is required and must not be blank")
        @Size(max = 1000, message = "Bio must not exceed 1000 characters")
        String bio,

        @Size(max = 255, message = "City must not exceed 255 characters")
        String city,

        @NotNull(message = "Years of experience is required")
        @PositiveOrZero(message = "Years of experience cannot be negative")
        @Max(value = 60, message = "Years of experience cannot exceed 60")
        Integer yearsOfExperience,

        @Size(max = 255, message = "Github URL must not exceed 255 characters")
        String githubUrl,

        @Size(max = 255, message = "LinkedIn URL must not exceed 255 characters")
        String linkedInUrl,

        List<String> skills
) {
}