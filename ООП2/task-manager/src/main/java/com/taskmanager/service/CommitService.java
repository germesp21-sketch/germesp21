package com.taskmanager.service;

import com.taskmanager.dto.CommitDTO;
import com.taskmanager.entity.Commit;
import com.taskmanager.entity.Developer;
import com.taskmanager.entity.Task;
import com.taskmanager.exception.ResourceNotFoundException;
import com.taskmanager.repository.CommitRepository;
import com.taskmanager.repository.DeveloperRepository;
import com.taskmanager.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommitService {

    private final CommitRepository commitRepository;
    private final DeveloperRepository developerRepository;
    private final TaskRepository taskRepository;

    public List<CommitDTO> findAll() {
        return commitRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public CommitDTO findById(Long id) {
        Commit commit = commitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Commit", id));
        return toDTO(commit);
    }

    public List<CommitDTO> findByTaskId(Long taskId) {
        return commitRepository.findByTaskId(taskId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<CommitDTO> findByDeveloperId(Long developerId) {
        return commitRepository.findByDeveloperId(developerId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public CommitDTO create(CommitDTO dto) {
        Developer dev = developerRepository.findById(dto.getDeveloperId())
                .orElseThrow(() -> new ResourceNotFoundException("Developer", dto.getDeveloperId()));
        Task task = taskRepository.findById(dto.getTaskId())
                .orElseThrow(() -> new ResourceNotFoundException("Task", dto.getTaskId()));

        Commit commit = Commit.builder()
                .commitHash(dto.getCommitHash())
                .message(dto.getMessage())
                .commitDate(dto.getCommitDate() != null ? LocalDateTime.parse(dto.getCommitDate()) : LocalDateTime.now())
                .linesAdded(dto.getLinesAdded())
                .linesRemoved(dto.getLinesRemoved())
                .filesChanged(dto.getFilesChanged())
                .developer(dev)
                .task(task)
                .build();
        return toDTO(commitRepository.save(commit));
    }

    @Transactional
    public void delete(Long id) {
        if (!commitRepository.existsById(id)) {
            throw new ResourceNotFoundException("Commit", id);
        }
        commitRepository.deleteById(id);
    }

    private CommitDTO toDTO(Commit commit) {
        return CommitDTO.builder()
                .id(commit.getId())
                .commitHash(commit.getCommitHash())
                .message(commit.getMessage())
                .commitDate(commit.getCommitDate().toString())
                .linesAdded(commit.getLinesAdded())
                .linesRemoved(commit.getLinesRemoved())
                .filesChanged(commit.getFilesChanged())
                .developerId(commit.getDeveloper().getId())
                .taskId(commit.getTask().getId())
                .build();
    }
}