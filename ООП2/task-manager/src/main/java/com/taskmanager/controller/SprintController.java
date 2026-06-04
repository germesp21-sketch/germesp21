package com.taskmanager.controller;

import com.taskmanager.dto.SprintDTO;
import com.taskmanager.service.SprintService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sprints")
@RequiredArgsConstructor
public class SprintController {

    private final SprintService sprintService;

    @GetMapping
    public ResponseEntity<List<SprintDTO>> getAll() {
        return ResponseEntity.ok(sprintService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SprintDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(sprintService.findById(id));
    }

    @GetMapping("/by-project/{projectId}")
    public ResponseEntity<List<SprintDTO>> getByProjectId(@PathVariable Long projectId) {
        return ResponseEntity.ok(sprintService.findByProjectId(projectId));
    }

    @PostMapping
    public ResponseEntity<SprintDTO> create(@RequestBody SprintDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(sprintService.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SprintDTO> update(@PathVariable Long id, @RequestBody SprintDTO dto) {
        return ResponseEntity.ok(sprintService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        sprintService.delete(id);
        return ResponseEntity.noContent().build();
    }
}