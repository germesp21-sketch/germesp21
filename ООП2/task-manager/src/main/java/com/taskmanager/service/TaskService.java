package com.taskmanager.service;

import com.taskmanager.dto.*;
import com.taskmanager.entity.*;
import com.taskmanager.exception.ResourceNotFoundException;
import com.taskmanager.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final SprintRepository sprintRepository;
    private final DeveloperRepository developerRepository;
    private final TimeEntryRepository timeEntryRepository;
    private final CommitRepository commitRepository;

    public List<TaskDTO> findAll() {
        return taskRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public TaskDTO findById(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", id));
        return toDTO(task);
    }

    public List<TaskDTO> findByProjectId(Long projectId) {
        return taskRepository.findByProjectId(projectId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<TaskDTO> findBySprintId(Long sprintId) {
        return taskRepository.findBySprintId(sprintId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<TaskDTO> findByAssigneeId(Long assigneeId) {
        return taskRepository.findByAssigneeId(assigneeId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public TaskDTO create(TaskDTO dto) {
        Project project = projectRepository.findById(dto.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project", dto.getProjectId()));

        Task.TaskBuilder builder = Task.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .priority(Task.TaskPriority.valueOf(dto.getPriority()))
                .complexity(Task.TaskComplexity.valueOf(dto.getComplexity()))
                .status(Task.TaskStatus.valueOf(dto.getStatus()))
                .storyPoints(dto.getStoryPoints())
                .deadline(dto.getDeadline())
                .estimatedHours(dto.getEstimatedHours())
                .project(project);

        if (dto.getSprintId() != null) {
            Sprint sprint = sprintRepository.findById(dto.getSprintId())
                    .orElseThrow(() -> new ResourceNotFoundException("Sprint", dto.getSprintId()));
            builder.sprint(sprint);
        }

        if (dto.getAssigneeId() != null) {
            Developer dev = developerRepository.findById(dto.getAssigneeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Developer", dto.getAssigneeId()));
            builder.assignee(dev);
        }

        return toDTO(taskRepository.save(builder.build()));
    }

    @Transactional
    public TaskDTO update(Long id, TaskDTO dto) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", id));

        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setPriority(Task.TaskPriority.valueOf(dto.getPriority()));
        task.setComplexity(Task.TaskComplexity.valueOf(dto.getComplexity()));
        task.setStatus(Task.TaskStatus.valueOf(dto.getStatus()));
        task.setStoryPoints(dto.getStoryPoints());
        task.setDeadline(dto.getDeadline());
        task.setEstimatedHours(dto.getEstimatedHours());

        if (dto.getProjectId() != null) {
            Project project = projectRepository.findById(dto.getProjectId())
                    .orElseThrow(() -> new ResourceNotFoundException("Project", dto.getProjectId()));
            task.setProject(project);
        }

        if (dto.getSprintId() != null) {
            Sprint sprint = sprintRepository.findById(dto.getSprintId())
                    .orElseThrow(() -> new ResourceNotFoundException("Sprint", dto.getSprintId()));
            task.setSprint(sprint);
        } else {
            task.setSprint(null);
        }

        if (dto.getAssigneeId() != null) {
            Developer dev = developerRepository.findById(dto.getAssigneeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Developer", dto.getAssigneeId()));
            task.setAssignee(dev);
        } else {
            task.setAssignee(null);
        }

        return toDTO(taskRepository.save(task));
    }

    @Transactional
    public void delete(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new ResourceNotFoundException("Task", id);
        }
        taskRepository.deleteById(id);
    }

    /**
     * Расчет общего времени, затраченного на задачу.
     * Суммирует все TimeEntry для задачи и количество коммитов.
     */
    public TaskTimeSummaryDTO getTaskTimeSummary(Long taskId) {
        Task task = taskRepository.findByIdWithTimeEntries(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", taskId));

        Double totalHours = timeEntryRepository.totalHoursByTaskId(taskId);
        if (totalHours == null) totalHours = 0.0;

        Integer totalCommits = commitRepository.countByTaskId(taskId);
        if (totalCommits == null) totalCommits = 0;

        Double estimated = task.getEstimatedHours() != null ? task.getEstimatedHours() : 0.0;
        Double remaining = estimated - totalHours;
        if (remaining < 0) remaining = 0;

        return TaskTimeSummaryDTO.builder()
                .taskId(task.getId())
                .taskTitle(task.getTitle())
                .totalHoursSpent(Math.round(totalHours * 100.0) / 100.0)
                .estimatedHours(estimated)
                .hoursRemaining(Math.round(remaining * 100.0) / 100.0)
                .totalCommits(totalCommits)
                .build();
    }

    private TaskDTO toDTO(Task task) {
        return TaskDTO.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .priority(task.getPriority().name())
                .complexity(task.getComplexity().name())
                .status(task.getStatus().name())
                .storyPoints(task.getStoryPoints())
                .deadline(task.getDeadline())
                .estimatedHours(task.getEstimatedHours())
                .projectId(task.getProject().getId())
                .sprintId(task.getSprint() != null ? task.getSprint().getId() : null)
                .assigneeId(task.getAssignee() != null ? task.getAssignee().getId() : null)
                .build();
    }
}