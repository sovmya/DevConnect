package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

// Full replacement (PUT): optional fields that are omitted/null are cleared (skills becomes empty).
public record UpdateProjectRequest(

        @NotBlank(message = "Project title is required")
        @Size(max = 255, message = "Project title must not exceed 255 characters")
        String projectTitle,

        @NotBlank(message = "Project description is required")
        @Size(max = 255, message = "Project description must not exceed 255 characters")
        String projectDescription,

        List<String> skills,

        @Size(max = 255, message = "GitHub URL must not exceed 255 characters")
        String gitHubUrl,

        @NotNull(message = "ownerId is required")
        Long ownerId
) {
}