package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;
    private final DeveloperMapper developerMapper;

    public DeveloperServiceImpl(DeveloperRepository developerRepository,
                                SkillRepository skillRepository,
                                DeveloperMapper developerMapper) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
        this.developerMapper = developerMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(developerMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponse getDeveloperById(Long id) {
        return developerMapper.toResponse(findDeveloper(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getDevelopersBySkill(String skill) {
        return developerRepository.searchBySkill(skill.trim()).stream()
                .map(developerMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponse createDeveloper(CreateDeveloperRequest request) {
        if (developerRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("A developer with email " + request.email() + " already exists");
        }
        if (developerRepository.existsByPhoneNumber(request.phoneNumber())) {
            throw new DuplicateResourceException(
                    "A developer with phone number " + request.phoneNumber() + " already exists");
        }

        Developer developer = new Developer();
        applyFullFields(developer, request.name(), request.email(), request.phoneNumber(), request.bio(),
                request.city(), request.yearsOfExperience(), request.githubUrl(), request.linkedInUrl(),
                request.skills());

        return developerMapper.toResponse(developerRepository.saveAndFlush(developer));
    }

    @Override
    @Transactional
    public DeveloperResponse replaceDeveloper(Long id, UpdateDeveloperRequest request) {
        Developer developer = findDeveloper(id);

        if (developerRepository.existsByEmailAndIdNot(request.email(), id)) {
            throw new DuplicateResourceException("Another developer already uses email " + request.email());
        }
        if (developerRepository.existsByPhoneNumberAndIdNot(request.phoneNumber(), id)) {
            throw new DuplicateResourceException(
                    "Another developer already uses phone number " + request.phoneNumber());
        }

        applyFullFields(developer, request.name(), request.email(), request.phoneNumber(), request.bio(),
                request.city(), request.yearsOfExperience(), request.githubUrl(), request.linkedInUrl(),
                request.skills());

        return developerMapper.toResponse(developerRepository.saveAndFlush(developer));
    }

    @Override
    @Transactional
    public DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest request) {
        Developer developer = findDeveloper(id);

        if (request.email() != null && developerRepository.existsByEmailAndIdNot(request.email(), id)) {
            throw new DuplicateResourceException("Another developer already uses email " + request.email());
        }
        if (request.phoneNumber() != null
                && developerRepository.existsByPhoneNumberAndIdNot(request.phoneNumber(), id)) {
            throw new DuplicateResourceException(
                    "Another developer already uses phone number " + request.phoneNumber());
        }

        // Only non-null fields are applied; null (omitted or explicit) means "leave unchanged"
        if (request.name() != null) {
            developer.setName(request.name());
        }
        if (request.email() != null) {
            developer.setEmail(request.email());
        }
        if (request.phoneNumber() != null) {
            developer.setPhoneNumber(request.phoneNumber());
        }
        if (request.bio() != null) {
            developer.setBio(request.bio());
        }
        if (request.city() != null) {
            developer.setCity(request.city());
        }
        if (request.yearsOfExperience() != null) {
            developer.setYearsOfExperience(request.yearsOfExperience().doubleValue());
        }
        if (request.githubUrl() != null) {
            developer.setGithubInURL(request.githubUrl());
        }
        if (request.linkedInUrl() != null) {
            developer.setLinkedInURL(request.linkedInUrl());
        }
        if (request.skills() != null) {
            replaceSkills(developer, request.skills());
        }

        return developerMapper.toResponse(developerRepository.saveAndFlush(developer));
    }

    // ---------- helpers ----------

    private Developer findDeveloper(Long id) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id: " + id));
    }

    private void applyFullFields(Developer developer, String name, String email, String phoneNumber,
                                 String bio, String city, Integer yearsOfExperience,
                                 String githubUrl, String linkedInUrl, List<String> skills) {
        developer.setName(name);
        developer.setEmail(email);
        developer.setPhoneNumber(phoneNumber);
        developer.setBio(bio);
        developer.setCity(city);
        developer.setYearsOfExperience(yearsOfExperience == null ? null : yearsOfExperience.doubleValue());
        developer.setGithubInURL(githubUrl);
        developer.setLinkedInURL(linkedInUrl);
        replaceSkills(developer, skills);
    }

    private void replaceSkills(Developer developer, List<String> skillNames) {
        List<Skill> resolved = resolveSkills(skillNames);
        developer.getSkills().clear();
        developer.getSkills().addAll(resolved);
    }

    // Find each skill by name (case-insensitive) or create it; removes blanks and duplicates
    private List<Skill> resolveSkills(List<String> skillNames) {
        List<Skill> result = new ArrayList<>();
        if (skillNames == null) {
            return result;
        }
        Set<String> seen = new HashSet<>();
        for (String raw : skillNames) {
            if (raw == null || raw.isBlank()) {
                continue;
            }
            String name = raw.trim();
            if (!seen.add(name.toLowerCase())) {
                continue;
            }
            Skill skill = skillRepository.findByNameIgnoreCase(name)
                    .orElseGet(() -> skillRepository.save(new Skill(name)));
            result.add(skill);
        }
        return result;
    }
}