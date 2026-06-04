package com.taskmanager.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "developers")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Developer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "qualification_level", nullable = false)
    @Enumerated(EnumType.STRING)
    private QualificationLevel qualificationLevel;

    @Column(name = "employment_percentage", nullable = false)
    private Integer employmentPercentage; // 0-100%

    @Column(name = "hourly_rate")
    private Double hourlyRate;

    @OneToMany(mappedBy = "assignee", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Task> tasks = new ArrayList<>();

    @OneToMany(mappedBy = "developer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Commit> commits = new ArrayList<>();

    @OneToMany(mappedBy = "developer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<TimeEntry> timeEntries = new ArrayList<>();

    public enum QualificationLevel {
        JUNIOR, MIDDLE, SENIOR, LEAD
    }
}