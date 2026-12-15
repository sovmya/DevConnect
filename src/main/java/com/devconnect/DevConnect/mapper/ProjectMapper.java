package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.model.Project;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ProjectMapper {

    public ProjectResponse toResponse(Project project) {
        List<Long> memberIds = project.getMembers() == null
                ? List.of()
                : project.getMembers().stream().map(m -> m.getDeveloper().getId()).toList();

        List<String> skills = project.getSkills() == null
                ? List.of()
                : List.copyOf(project.getSkills());

        return new ProjectResponse(
                project.getProjectId(),
                project.getProjectTitle(),
                project.getProjectDescription(),
                skills,
                project.getGitHubUrl(),
                project.getProjectOwner().getId(),
                memberIds,
                project.getProjectCreatedAt()
        );
    }
}