package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.skill.CreateSkillRequestDTO;
import com.devconnect.DevConnect.dto.skill.SkillResponseDTO;
import com.devconnect.DevConnect.service.SkillService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Supporting endpoints so skills can be created and their IDs looked up,
 * since developer requests reference skills by ID.
 */
@RestController
@RequestMapping("/api/v1/skills")
public class SkillController {

    private final SkillService skillService;

    public SkillController(SkillService skillService) {
        this.skillService = skillService;
    }

    @GetMapping
    public ResponseEntity<List<SkillResponseDTO>> getAllSkills() {
        return ResponseEntity.ok(skillService.getAllSkills());
    }

    // 201 on success, 409 if a skill with the same name (case-insensitive) exists
    @PostMapping
    public ResponseEntity<SkillResponseDTO> createSkill(@Valid @RequestBody CreateSkillRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(skillService.createSkill(request));
    }
}
