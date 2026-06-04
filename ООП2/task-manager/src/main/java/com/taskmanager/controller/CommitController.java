package com.taskmanager.controller;

import com.taskmanager.dto.CommitDTO;
import com.taskmanager.service.CommitService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/commits")
@RequiredArgsConstructor
public class CommitController {

    private final CommitService commitService;

    @GetMapping
    public ResponseEntity<List<CommitDTO>> getAll() {
        return ResponseEntity.ok(commitService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CommitDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(commitService.findById(id));
    }

    @GetMapping("/by-task/{taskId}")
    public ResponseEntity<List<CommitDTO>> getByTaskId(@PathVariable Long taskId) {
        return ResponseEntity.ok(commitService.findByTaskId(taskId));
    }

    @GetMapping("/by-developer/{developerId}")
    public ResponseEntity<List<CommitDTO>> getByDeveloperId(@PathVariable Long developerId) {
        return ResponseEntity.ok(commitService.findByDeveloperId(developerId));
    }

    @PostMapping
    public ResponseEntity<CommitDTO> create(@RequestBody CommitDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(commitService.create(dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        commitService.delete(id);
        return ResponseEntity.noContent().build();
    }
}