package com.taskmanager.controller;

import com.taskmanager.dto.DeveloperDTO;
import com.taskmanager.dto.DeveloperWorkloadDTO;
import com.taskmanager.service.DeveloperService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/developers")
@RequiredArgsConstructor
public class DeveloperController {

    private final DeveloperService developerService;

    @GetMapping
    public ResponseEntity<List<DeveloperDTO>> getAll() {
        return ResponseEntity.ok(developerService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeveloperDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(developerService.findById(id));
    }

    @PostMapping
    public ResponseEntity<DeveloperDTO> create(@RequestBody DeveloperDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(developerService.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DeveloperDTO> update(@PathVariable Long id, @RequestBody DeveloperDTO dto) {
        return ResponseEntity.ok(developerService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        developerService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/workload")
    public ResponseEntity<List<DeveloperWorkloadDTO>> getWorkload() {
        return ResponseEntity.ok(developerService.getWorkloadAnalysis());
    }
}