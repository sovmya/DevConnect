package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final ProjectMapper projectMapper;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              ProjectMapper projectMapper) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.projectMapper = projectMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long projectId) {
        return projectMapper.toResponse(findProject(projectId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsBySkill(String skill) {
        return projectRepository.searchBySkill(skill.trim()).stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer not found with id: " + developerId);
        }
        return projectRepository.findByDeveloperId(developerId).stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request) {
        Developer owner = findOwner(request.ownerId());
        String title = request.projectTitle().trim();

        if (projectRepository.existsByProjectTitleIgnoreCaseAndProjectOwner_Id(title, owner.getId())) {
            throw new DuplicateResourceException(
                    "Developer " + owner.getId() + " already has a project titled '" + title + "'");
        }

        Project project = new Project();
        project.setProjectTitle(title);
        project.setProjectDescription(request.projectDescription());
        project.setGitHubUrl(request.gitHubUrl());
        project.setProjectOwner(owner);
        project.getSkills().addAll(cleanSkills(request.skills()));

        return projectMapper.toResponse(projectRepository.saveAndFlush(project));
    }

    @Override
    @Transactional
    public ProjectResponse replaceProject(Long projectId, UpdateProjectRequest request) {
        Project project = findProject(projectId);
        Developer owner = findOwner(request.ownerId());
        String title = request.projectTitle().trim();

        if (projectRepository.existsByProjectTitleIgnoreCaseAndProjectOwner_IdAndProjectIdNot(
                title, owner.getId(), projectId)) {
            throw new DuplicateResourceException(
                    "Developer " + owner.getId() + " already has a project titled '" + title + "'");
        }

        project.setProjectTitle(title);
        project.setProjectDescription(request.projectDescription());
        project.setGitHubUrl(request.gitHubUrl());
        project.setProjectOwner(owner);
        project.getSkills().clear();
        project.getSkills().addAll(cleanSkills(request.skills()));

        return projectMapper.toResponse(projectRepository.saveAndFlush(project));
    }

    @Override
    @Transactional
    public ProjectResponse updateProject(Long projectId, PatchProjectRequest request) {
        Project project = findProject(projectId);

        // Work out the title/owner the project WILL have, then check duplicates against that
        String title = request.projectTitle() != null ? request.projectTitle().trim() : project.getProjectTitle();
        Developer owner = request.ownerId() != null ? findOwner(request.ownerId()) : project.getProjectOwner();

        if (projectRepository.existsByProjectTitleIgnoreCaseAndProjectOwner_IdAndProjectIdNot(
                title, owner.getId(), projectId)) {
            throw new DuplicateResourceException(
                    "Developer " + owner.getId() + " already has a project titled '" + title + "'");
        }

        // Only non-null fields are applied; null (omitted or explicit) means "leave unchanged"
        if (request.projectTitle() != null) {
            project.setProjectTitle(title);
        }
        if (request.projectDescription() != null) {
            project.setProjectDescription(request.projectDescription());
        }
        if (request.gitHubUrl() != null) {
            project.setGitHubUrl(request.gitHubUrl());
        }
        if (request.ownerId() != null) {
            project.setProjectOwner(owner);
        }
        if (request.skills() != null) {
            project.getSkills().clear();
            project.getSkills().addAll(cleanSkills(request.skills()));
        }

        return projectMapper.toResponse(projectRepository.saveAndFlush(project));
    }

    // ---------- helpers ----------

    private Project findProject(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));
    }

    private Developer findOwner(Long ownerId) {
        return developerRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Owner developer not found with id: " + ownerId));
    }

    // Trim, drop blanks, drop case-insensitive duplicates
    private List<String> cleanSkills(List<String> skills) {
        List<String> result = new ArrayList<>();
        if (skills == null) {
            return result;
        }
        Set<String> seen = new HashSet<>();
        for (String raw : skills) {
            if (raw == null || raw.isBlank()) {
                continue;
            }
            String skill = raw.trim();
            if (seen.add(skill.toLowerCase())) {
                result.add(skill);
            }
        }
        return result;
    }
}