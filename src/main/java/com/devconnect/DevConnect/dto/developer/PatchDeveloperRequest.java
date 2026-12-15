package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;

import java.util.List;

// Partial update (PATCH): every field is optional.
// Omitted fields AND explicit nulls are both treated as "no change".
// If "skills" is sent (even as []), the skill list is replaced.
public record PatchDeveloperRequest(

        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
        String name,

        @Email(message = "Email must be a valid email address")
        @Size(max = 100, message = "Email must not exceed 100 characters")
        String email,

        @Pattern(
                regexp = "^\\+[1-9]\\d{0,2}-\\d{5,16}$",
                message = "Phone number must follow +<Country Code>-<PhoneNumber> format (e.g., +91-9876543210)"
        )
        String phoneNumber,

        @Size(min = 1, max = 1000, message = "Bio must be between 1 and 1000 characters")
        String bio,

        @Size(max = 255, message = "City must not exceed 255 characters")
        String city,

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