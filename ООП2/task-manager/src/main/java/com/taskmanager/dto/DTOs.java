package com.taskmanager.dto;

import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DeveloperDTO {
    private Long id;
    private String name;
    private String email;
    private String qualificationLevel;
    private Integer employmentPercentage;
    private Double hourlyRate;
}

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ProjectDTO {
    private Long id;
    private String name;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private Double estimatedHours;
    private String status;
}

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class SprintDTO {
    private Long id;
    private String name;
    private String goal;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer durationDays;
    private String status;
    private Long projectId;
}

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TaskDTO {
    private Long id;
    private String title;
    private String description;
    private String priority;
    private String complexity;
    private String status;
    private Integer storyPoints;
    private LocalDate deadline;
    private Double estimatedHours;
    private Long projectId;
    private Long sprintId;
    private Long assigneeId;
}

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CommitDTO {
    private Long id;
    private String commitHash;
    private String message;
    private String commitDate;
    private Integer linesAdded;
    private Integer linesRemoved;
    private Integer filesChanged;
    private Long developerId;
    private Long taskId;
}

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TimeEntryDTO {
    private Long id;
    private Double hoursSpent;
    private String entryDate;
    private String description;
    private Long developerId;
    private Long taskId;
}

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TaskTimeSummaryDTO {
    private Long taskId;
    private String taskTitle;
    private Double totalHoursSpent;
    private Double estimatedHours;
    private Double hoursRemaining;
    private Integer totalCommits;
}

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DeveloperWorkloadDTO {
    private Long developerId;
    private String developerName;
    private String qualificationLevel;
    private Integer employmentPercentage;
    private Double totalHoursLogged;
    private Integer activeTasksCount;
    private Double workloadPercentage;
}

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ProjectForecastDTO {
    private Long projectId;
    private String projectName;
    private Double totalEstimatedHours;
    private Double totalHoursSpent;
    private Double completedPercentage;
    private Double teamVelocityHoursPerDay;
    private Integer estimatedDaysRemaining;
    private LocalDate predictedEndDate;
    private String status;
}

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ErrorResponse {
    private int status;
    private String message;
    private long timestamp;
}