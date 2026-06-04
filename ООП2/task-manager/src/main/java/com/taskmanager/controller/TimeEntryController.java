package com.taskmanager.controller;

import com.taskmanager.dto.TimeEntryDTO;
import com.taskmanager.service.TimeEntryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/time-entries")
@RequiredArgsConstructor
public class TimeEntryController {

    private final TimeEntryService timeEntryService;

    @GetMapping
    public ResponseEntity<List<TimeEntryDTO>> getAll() {
        return ResponseEntity.ok(timeEntryService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TimeEntryDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(timeEntryService.findById(id));
    }

    @GetMapping("/by-task/{taskId}")
    public ResponseEntity<List<TimeEntryDTO>> getByTaskId(@PathVariable Long taskId) {
        return ResponseEntity.ok(timeEntryService.findByTaskId(taskId));
    }

    @GetMapping("/by-developer/{developerId}")
    public ResponseEntity<List<TimeEntryDTO>> getByDeveloperId(@PathVariable Long developerId) {
        return ResponseEntity.ok(timeEntryService.findByDeveloperId(developerId));
    }

    @PostMapping
    public ResponseEntity<TimeEntryDTO> create(@RequestBody TimeEntryDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(timeEntryService.create(dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        timeEntryService.delete(id);
        return ResponseEntity.noContent().build();
    }
}