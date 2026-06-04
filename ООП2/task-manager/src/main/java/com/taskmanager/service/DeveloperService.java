package com.taskmanager.service;

import com.taskmanager.dto.*;
import com.taskmanager.entity.Developer;
import com.taskmanager.exception.ResourceNotFoundException;
import com.taskmanager.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DeveloperService {

    private final DeveloperRepository developerRepository;
    private final TaskRepository taskRepository;
    private final TimeEntryRepository timeEntryRepository;

    public List<DeveloperDTO> findAll() {
        return developerRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public DeveloperDTO findById(Long id) {
        Developer dev = developerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", id));
        return toDTO(dev);
    }

    @Transactional
    public DeveloperDTO create(DeveloperDTO dto) {
        Developer dev = Developer.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .qualificationLevel(Developer.QualificationLevel.valueOf(dto.getQualificationLevel()))
                .employmentPercentage(dto.getEmploymentPercentage())
                .hourlyRate(dto.getHourlyRate())
                .build();
        return toDTO(developerRepository.save(dev));
    }

    @Transactional
    public DeveloperDTO update(Long id, DeveloperDTO dto) {
        Developer dev = developerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", id));
        dev.setName(dto.getName());
        dev.setEmail(dto.getEmail());
        dev.setQualificationLevel(Developer.QualificationLevel.valueOf(dto.getQualificationLevel()));
        dev.setEmploymentPercentage(dto.getEmploymentPercentage());
        dev.setHourlyRate(dto.getHourlyRate());
        return toDTO(developerRepository.save(dev));
    }

    @Transactional
    public void delete(Long id) {
        if (!developerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Developer", id);
        }
        developerRepository.deleteById(id);
    }

    /**
     * Определение наиболее загруженных разработчиков.
     * Загрузка рассчитывается как (затраченные часы / (занятость% * стандартные часы)) * 100
     */
    public List<DeveloperWorkloadDTO> getWorkloadAnalysis() {
        List<Developer> developers = developerRepository.findAll();
        double standardHours = 160.0; // 160 hours per month standard

        return developers.stream().map(dev -> {
            Double totalHours = timeEntryRepository.totalHoursByDeveloperId(dev.getId());
            if (totalHours == null) totalHours = 0.0;

            Integer activeTasks = taskRepository.countActiveTasksByDeveloper(dev.getId());
            if (activeTasks == null) activeTasks = 0;

            double maxHours = standardHours * (dev.getEmploymentPercentage() / 100.0);
            double workloadPct = maxHours > 0 ? (totalHours / maxHours) * 100 : 0;

            return DeveloperWorkloadDTO.builder()
                    .developerId(dev.getId())
                    .developerName(dev.getName())
                    .qualificationLevel(dev.getQualificationLevel().name())
                    .employmentPercentage(dev.getEmploymentPercentage())
                    .totalHoursLogged(Math.round(totalHours * 100.0) / 100.0)
                    .activeTasksCount(activeTasks)
                    .workloadPercentage(Math.round(workloadPct * 100.0) / 100.0)
                    .build();
        }).sorted((a, b) -> Double.compare(b.getWorkloadPercentage(), a.getWorkloadPercentage()))
                .collect(Collectors.toList());
    }

    private DeveloperDTO toDTO(Developer dev) {
        return DeveloperDTO.builder()
                .id(dev.getId())
                .name(dev.getName())
                .email(dev.getEmail())
                .qualificationLevel(dev.getQualificationLevel().name())
                .employmentPercentage(dev.getEmploymentPercentage())
                .hourlyRate(dev.getHourlyRate())
                .build();
    }
}