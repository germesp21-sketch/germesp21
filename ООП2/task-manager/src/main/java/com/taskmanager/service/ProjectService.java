package com.taskmanager.service;

import com.taskmanager.dto.*;
import com.taskmanager.entity.Project;
import com.taskmanager.entity.Task;
import com.taskmanager.exception.ResourceNotFoundException;
import com.taskmanager.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final TimeEntryRepository timeEntryRepository;
    private final TaskRepository taskRepository;

    public List<ProjectDTO> findAll() {
        return projectRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public ProjectDTO findById(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", id));
        return toDTO(project);
    }

    @Transactional
    public ProjectDTO create(ProjectDTO dto) {
        Project project = Project.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .startDate(dto.getStartDate())
                .endDate(dto.getEndDate())
                .estimatedHours(dto.getEstimatedHours())
                .status(Project.ProjectStatus.valueOf(dto.getStatus()))
                .build();
        return toDTO(projectRepository.save(project));
    }

    @Transactional
    public ProjectDTO update(Long id, ProjectDTO dto) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", id));
        project.setName(dto.getName());
        project.setDescription(dto.getDescription());
        project.setStartDate(dto.getStartDate());
        project.setEndDate(dto.getEndDate());
        project.setEstimatedHours(dto.getEstimatedHours());
        project.setStatus(Project.ProjectStatus.valueOf(dto.getStatus()));
        return toDTO(projectRepository.save(project));
    }

    @Transactional
    public void delete(Long id) {
        if (!projectRepository.existsById(id)) {
            throw new ResourceNotFoundException("Project", id);
        }
        projectRepository.deleteById(id);
    }

    /**
     * Прогнозирование сроков выполнения проекта на основе текущей скорости команды.
     * Скорость = общие затраченные часы / количество дней с начала проекта.
     * Оставшиеся часы = общие оцененные часы - затраченные часы.
     * Прогноз = сегодня + (оставшиеся часы / скорость в день).
     */
    public ProjectForecastDTO getProjectForecast(Long projectId) {
        Project project = projectRepository.findByIdWithTasks(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId));

        Double totalSpent = timeEntryRepository.totalHoursByProjectId(projectId);
        if (totalSpent == null) totalSpent = 0.0;

        // Calculate total estimated hours from all tasks
        Double totalEstimated = project.getTasks().stream()
                .filter(t -> t.getEstimatedHours() != null)
                .mapToDouble(Task::getEstimatedHours)
                .sum();
        if (totalEstimated == 0 && project.getEstimatedHours() != null) {
            totalEstimated = project.getEstimatedHours();
        }

        // Calculate completed percentage based on DONE tasks
        long totalTasks = project.getTasks().size();
        long doneTasks = project.getTasks().stream()
                .filter(t -> t.getStatus() == Task.TaskStatus.DONE)
                .count();
        double completedPct = totalTasks > 0 ? (doneTasks * 100.0 / totalTasks) : 0.0;

        // Calculate team velocity (hours per day)
        LocalDate startDate = project.getStartDate() != null ? project.getStartDate() : LocalDate.now();
        long daysSinceStart = ChronoUnit.DAYS.between(startDate, LocalDate.now());
        if (daysSinceStart < 1) daysSinceStart = 1;

        double velocityPerDay = totalSpent / daysSinceStart;

        // Forecast remaining days
        double remainingHours = totalEstimated - totalSpent;
        if (remainingHours < 0) remainingHours = 0;

        int estimatedDaysRemaining = velocityPerDay > 0
                ? (int) Math.ceil(remainingHours / velocityPerDay)
                : 0;

        LocalDate predictedEndDate = estimatedDaysRemaining > 0
                ? LocalDate.now().plusDays(estimatedDaysRemaining)
                : LocalDate.now();

        return ProjectForecastDTO.builder()
                .projectId(project.getId())
                .projectName(project.getName())
                .totalEstimatedHours(Math.round(totalEstimated * 100.0) / 100.0)
                .totalHoursSpent(Math.round(totalSpent * 100.0) / 100.0)
                .completedPercentage(Math.round(completedPct * 100.0) / 100.0)
                .teamVelocityHoursPerDay(Math.round(velocityPerDay * 100.0) / 100.0)
                .estimatedDaysRemaining(estimatedDaysRemaining)
                .predictedEndDate(predictedEndDate)
                .status(project.getStatus().name())
                .build();
    }

    private ProjectDTO toDTO(Project project) {
        return ProjectDTO.builder()
                .id(project.getId())
                .name(project.getName())
                .description(project.getDescription())
                .startDate(project.getStartDate())
                .endDate(project.getEndDate())
                .estimatedHours(project.getEstimatedHours())
                .status(project.getStatus().name())
                .build();
    }
}