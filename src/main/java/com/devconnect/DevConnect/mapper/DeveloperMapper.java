package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DeveloperMapper {

    public DeveloperResponse toResponse(Developer developer) {
        List<String> skillNames = developer.getSkills() == null
                ? List.of()
                : developer.getSkills().stream().map(Skill::getName).toList();

        return new DeveloperResponse(
                developer.getId(),
                developer.getName(),
                developer.getEmail(),
                developer.getPhoneNumber(),
                developer.getBio(),
                developer.getCity(),
                developer.getYearsOfExperience(),
                developer.getGithubInURL(),
                developer.getLinkedInURL(),
                skillNames,
                developer.getCreatedAt(),
                developer.getUpdatedAt()
        );
    }
}