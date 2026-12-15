package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.InvalidRequestException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return DeveloperMapper.toResponseList(developerRepository.findAll(Sort.by("developerId")));
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperByID(Long developerId) {
        return DeveloperMapper.toResponse(findDeveloperOrThrow(developerId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        return DeveloperMapper.toResponseList(developerRepository.findDevelopersBySkill(skill.trim()));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO) {
        String email = normalizeEmail(requestDTO.getEmail());
        String phoneNumber = trim(requestDTO.getPhoneNumber());
        String gitHubUrl = trimToNull(requestDTO.getGitHubUrl());
        String linkedInUrl = trimToNull(requestDTO.getLinkedInUrl());

        //Duplicate Check
        if (developerRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("A developer with email '" + email + "' already exists");
        }
        if (developerRepository.existsByPhoneNumber(phoneNumber)) {
            throw new DuplicateResourceException("A developer with phone number '" + phoneNumber + "' already exists");
        }
        checkUrlsNotTaken(gitHubUrl, linkedInUrl, null);

        Developer newDeveloper = new Developer();
        newDeveloper.setName(trim(requestDTO.getName()));
        newDeveloper.setEmail(email);
        newDeveloper.setPhoneNumber(phoneNumber);
        newDeveloper.setBio(trim(requestDTO.getBio()));
        newDeveloper.setCity(trimToNull(requestDTO.getCity()));
        newDeveloper.setYearsOfExperience(requestDTO.getYearsOfExperience());
        newDeveloper.setGithubInURL(gitHubUrl);
        newDeveloper.setLinkedInURL(linkedInUrl);
        newDeveloper.setSkills(resolveSkills(requestDTO.getSkillIds()));

        Developer savedDeveloper = developerRepository.save(newDeveloper);
        return DeveloperMapper.toResponse(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO requestDTO) {
        Developer developer = findDeveloperOrThrow(developerId);

        String email = normalizeEmail(requestDTO.getEmail());
        String phoneNumber = trim(requestDTO.getPhoneNumber());
        String gitHubUrl = trimToNull(requestDTO.getGitHubUrl());
        String linkedInUrl = trimToNull(requestDTO.getLinkedInUrl());

        checkEmailNotTaken(email, developerId);
        checkPhoneNotTaken(phoneNumber, developerId);
        checkUrlsNotTaken(gitHubUrl, linkedInUrl, developerId);

        developer.setName(trim(requestDTO.getName()));
        developer.setEmail(email);
        developer.setPhoneNumber(phoneNumber);
        developer.setBio(trim(requestDTO.getBio()));
        developer.setCity(trimToNull(requestDTO.getCity()));
        developer.setYearsOfExperience(requestDTO.getYearsOfExperience());
        developer.setGithubInURL(gitHubUrl);
        developer.setLinkedInURL(linkedInUrl);
        replaceSkills(developer, requestDTO.getSkillIds());

        return DeveloperMapper.toResponse(developerRepository.saveAndFlush(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO requestDTO) {
        Developer developer = findDeveloperOrThrow(developerId);

        if (requestDTO.getName() != null) {
            developer.setName(trim(requestDTO.getName()));
        }
        if (requestDTO.getEmail() != null) {
            String email = normalizeEmail(requestDTO.getEmail());
            checkEmailNotTaken(email, developerId);
            developer.setEmail(email);
        }
        if (requestDTO.getPhoneNumber() != null) {
            String phoneNumber = trim(requestDTO.getPhoneNumber());
            checkPhoneNotTaken(phoneNumber, developerId);
            developer.setPhoneNumber(phoneNumber);
        }
        if (requestDTO.getBio() != null) {
            developer.setBio(trim(requestDTO.getBio()));
        }
        if (requestDTO.getCity() != null) {
            developer.setCity(trimToNull(requestDTO.getCity()));
        }
        if (requestDTO.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(requestDTO.getYearsOfExperience());
        }
        if (requestDTO.getGitHubUrl() != null) {
            String gitHubUrl = trimToNull(requestDTO.getGitHubUrl());
            checkUrlsNotTaken(gitHubUrl, null, developerId);
            developer.setGithubInURL(gitHubUrl);
        }
        if (requestDTO.getLinkedInUrl() != null) {
            String linkedInUrl = trimToNull(requestDTO.getLinkedInUrl());
            checkUrlsNotTaken(null, linkedInUrl, developerId);
            developer.setLinkedInURL(linkedInUrl);
        }
        if (requestDTO.getSkillIds() != null) {
            replaceSkills(developer, requestDTO.getSkillIds());
        }

        return DeveloperMapper.toResponse(developerRepository.saveAndFlush(developer));
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id " + developerId));
    }

    private void replaceSkills(Developer developer, List<Long> skillIds) {
        List<Skill> newSkills = resolveSkills(skillIds);
        List<Long> before = developer.getSkills().stream().map(Skill::getSkillId).toList();
        List<Long> after = newSkills.stream().map(Skill::getSkillId).toList();
        if (!before.equals(after)) {
            developer.setSkills(newSkills);
            developer.setUpdatedAt(LocalDateTime.now());
        }
    }

    private List<Skill> resolveSkills(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return new ArrayList<>();
        }
        if (skillIds.contains(null)) {
            throw new InvalidRequestException("skillIds must not contain null values");
        }
        Set<Long> uniqueIds = new LinkedHashSet<>(skillIds);
        Map<Long, Skill> found = skillRepository.findAllById(uniqueIds).stream()
                .collect(Collectors.toMap(Skill::getSkillId, Function.identity()));

        List<Long> missing = uniqueIds.stream().filter(id -> !found.containsKey(id)).toList();
        if (!missing.isEmpty()) {
            throw new ResourceNotFoundException("Skill(s) not found with id " + missing);
        }
        return uniqueIds.stream().map(found::get).collect(Collectors.toCollection(ArrayList::new));
    }

    private void checkEmailNotTaken(String email, Long developerId) {
        if (developerRepository.existsByEmailAndDeveloperIdNot(email, developerId)) {
            throw new DuplicateResourceException("Another developer already uses email '" + email + "'");
        }
    }

    private void checkPhoneNotTaken(String phoneNumber, Long developerId) {
        if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId)) {
            throw new DuplicateResourceException("Another developer already uses phone number '" + phoneNumber + "'");
        }
    }

    private void checkUrlsNotTaken(String gitHubUrl, String linkedInUrl, Long developerId) {
        if (gitHubUrl != null) {
            boolean taken = developerId == null
                    ? developerRepository.existsByGithubInURL(gitHubUrl)
                    : developerRepository.existsByGithubInURLAndDeveloperIdNot(gitHubUrl, developerId);
            if (taken) {
                throw new DuplicateResourceException("GitHub URL '" + gitHubUrl + "' is already used by another developer");
            }
        }
        if (linkedInUrl != null) {
            boolean taken = developerId == null
                    ? developerRepository.existsByLinkedInURL(linkedInUrl)
                    : developerRepository.existsByLinkedInURLAndDeveloperIdNot(linkedInUrl, developerId);
            if (taken) {
                throw new DuplicateResourceException("LinkedIn URL '" + linkedInUrl + "' is already used by another developer");
            }
        }
    }

    private static String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    private static String trim(String value) {
        return value == null ? null : value.trim();
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
