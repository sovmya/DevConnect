package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.Size;

import java.util.List;

// Partial update (PATCH): every field is optional.
// Omitted fields AND explicit nulls are both treated as "no change".
// If "skills" is sent (even as []), the skill list is replaced.
public record PatchProjectRequest(

        @Size(min = 1, max = 255, message = "Project title must be between 1 and 255 characters")
        String projectTitle,

        @Size(min = 1, max = 255, message = "Project description must be between 1 and 255 characters")
        String projectDescription,

        List<String> skills,

        @Size(max = 255, message = "GitHub URL must not exceed 255 characters")
        String gitHubUrl,

        Long ownerId
) {
}