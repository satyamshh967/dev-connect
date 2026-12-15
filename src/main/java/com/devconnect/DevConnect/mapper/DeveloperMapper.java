package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.common.DeveloperSummaryDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.model.Developer;

import java.util.ArrayList;
import java.util.List;

/**
 * Converts Developer entities into response DTOs.
 *
 * Only the service layer uses this class. Request-to-entity copying lives in DeveloperServiceImpl,
 * because it has to run duplicate checks and resolve skill IDs through the repository first.
 */
public final class DeveloperMapper {

    private DeveloperMapper() {
    }

    public static DeveloperResponseDTO toResponse(Developer developer) {
        DeveloperResponseDTO dto = new DeveloperResponseDTO();
        dto.setId(developer.getDeveloperId());
        dto.setName(developer.getName());
        dto.setEmail(developer.getEmail());
        dto.setPhoneNumber(developer.getPhoneNumber());
        dto.setBio(developer.getBio());
        dto.setCity(developer.getCity());
        dto.setYearsOfExperience(developer.getYearsOfExperience());
        dto.setGitHubUrl(developer.getGithubInURL());
        dto.setLinkedInUrl(developer.getLinkedInURL());
        dto.setSkills(developer.getSkills() == null
                ? new ArrayList<>()
                : developer.getSkills().stream().map(SkillMapper::toResponse).toList());
        dto.setCreatedAt(developer.getCreatedAt());
        dto.setUpdatedAt(developer.getUpdatedAt());
        return dto;
    }

    public static List<DeveloperResponseDTO> toResponseList(List<Developer> developers) {
        return developers.stream().map(DeveloperMapper::toResponse).toList();
    }

    public static DeveloperSummaryDTO toSummary(Developer developer) {
        return new DeveloperSummaryDTO(developer.getDeveloperId(), developer.getName(), developer.getEmail());
    }
}
