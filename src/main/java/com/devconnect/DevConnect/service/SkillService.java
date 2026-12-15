package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.skill.CreateSkillRequestDTO;
import com.devconnect.DevConnect.dto.skill.SkillResponseDTO;

import java.util.List;

/**
 * Supporting service: developers reference skills by ID, so skills must be creatable through the API.
 */
public interface SkillService {

    List<SkillResponseDTO> getAllSkills();

    SkillResponseDTO createSkill(CreateSkillRequestDTO requestDTO);
}
