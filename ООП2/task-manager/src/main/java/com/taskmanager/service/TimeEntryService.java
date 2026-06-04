package com.taskmanager.service;

import com.taskmanager.dto.TimeEntryDTO;
import com.taskmanager.entity.Developer;
import com.taskmanager.entity.Task;
import com.taskmanager.entity.TimeEntry;
import com.taskmanager.exception.ResourceNotFoundException;
import com.taskmanager.repository.DeveloperRepository;
import com.taskmanager.repository.TaskRepository;
import com.taskmanager.repository.TimeEntryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TimeEntryService {

    private final TimeEntryRepository timeEntryRepository;
    private final DeveloperRepository developerRepository;
    private final TaskRepository taskRepository;

    public List<TimeEntryDTO> findAll() {
        return timeEntryRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public TimeEntryDTO findById(Long id) {
        TimeEntry entry = timeEntryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("TimeEntry", id));
        return toDTO(entry);
    }

    public List<TimeEntryDTO> findByTaskId(Long taskId) {
        return timeEntryRepository.findByTaskId(taskId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<TimeEntryDTO> findByDeveloperId(Long developerId) {
        return timeEntryRepository.findByDeveloperId(developerId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public TimeEntryDTO create(TimeEntryDTO dto) {
        Developer dev = developerRepository.findById(dto.getDeveloperId())
                .orElseThrow(() -> new ResourceNotFoundException("Developer", dto.getDeveloperId()));
        Task task = taskRepository.findById(dto.getTaskId())
                .orElseThrow(() -> new ResourceNotFoundException("Task", dto.getTaskId()));

        TimeEntry entry = TimeEntry.builder()
                .hoursSpent(dto.getHoursSpent())
                .entryDate(dto.getEntryDate() != null ? LocalDate.parse(dto.getEntryDate()) : LocalDate.now())
                .description(dto.getDescription())
                .developer(dev)
                .task(task)
                .build();
        return toDTO(timeEntryRepository.save(entry));
    }

    @Transactional
    public void delete(Long id) {
        if (!timeEntryRepository.existsById(id)) {
            throw new ResourceNotFoundException("TimeEntry", id);
        }
        timeEntryRepository.deleteById(id);
    }

    private TimeEntryDTO toDTO(TimeEntry entry) {
        return TimeEntryDTO.builder()
                .id(entry.getId())
                .hoursSpent(entry.getHoursSpent())
                .entryDate(entry.getEntryDate().toString())
                .description(entry.getDescription())
                .developerId(entry.getDeveloper().getId())
                .taskId(entry.getTask().getId())
                .build();
    }
}