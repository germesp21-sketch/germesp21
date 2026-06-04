package com.taskmanager.service;

import com.taskmanager.dto.SprintDTO;
import com.taskmanager.entity.Project;
import com.taskmanager.entity.Sprint;
import com.taskmanager.exception.ResourceNotFoundException;
import com.taskmanager.repository.ProjectRepository;
import com.taskmanager.repository.SprintRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SprintService {

    private final SprintRepository sprintRepository;
    private final ProjectRepository projectRepository;

    public List<SprintDTO> findAll() {
        return sprintRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public SprintDTO findById(Long id) {
        Sprint sprint = sprintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sprint", id));
        return toDTO(sprint);
    }

    public List<SprintDTO> findByProjectId(Long projectId) {
        return sprintRepository.findByProjectId(projectId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public SprintDTO create(SprintDTO dto) {
        Project project = projectRepository.findById(dto.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project", dto.getProjectId()));

        Sprint sprint = Sprint.builder()
                .name(dto.getName())
                .goal(dto.getGoal())
                .startDate(dto.getStartDate())
                .endDate(dto.getEndDate())
                .status(Sprint.SprintStatus.valueOf(dto.getStatus()))
                .project(project)
                .build();
        sprint.calculateDuration();
        return toDTO(sprintRepository.save(sprint));
    }

    @Transactional
    public SprintDTO update(Long id, SprintDTO dto) {
        Sprint sprint = sprintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sprint", id));
        sprint.setName(dto.getName());
        sprint.setGoal(dto.getGoal());
        sprint.setStartDate(dto.getStartDate());
        sprint.setEndDate(dto.getEndDate());
        sprint.setStatus(Sprint.SprintStatus.valueOf(dto.getStatus()));
        if (dto.getProjectId() != null) {
            Project project = projectRepository.findById(dto.getProjectId())
                    .orElseThrow(() -> new ResourceNotFoundException("Project", dto.getProjectId()));
            sprint.setProject(project);
        }
        sprint.calculateDuration();
        return toDTO(sprintRepository.save(sprint));
    }

    @Transactional
    public void delete(Long id) {
        if (!sprintRepository.existsById(id)) {
            throw new ResourceNotFoundException("Sprint", id);
        }
        sprintRepository.deleteById(id);
    }

    private SprintDTO toDTO(Sprint sprint) {
        return SprintDTO.builder()
                .id(sprint.getId())
                .name(sprint.getName())
                .goal(sprint.getGoal())
                .startDate(sprint.getStartDate())
                .endDate(sprint.getEndDate())
                .durationDays(sprint.getDurationDays())
                .status(sprint.getStatus().name())
                .projectId(sprint.getProject().getId())
                .build();
    }
}