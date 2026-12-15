package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.skill.SkillResponseDTO;
import com.devconnect.DevConnect.model.Skill;

/**
 * Converts Skill entities into SkillResponseDTOs.
 */
public final class SkillMapper {

    private SkillMapper() {
    }

    public static SkillResponseDTO toResponse(Skill skill) {
        return new SkillResponseDTO(skill.getSkillId(), skill.getName(), skill.getCategory());
    }
}
