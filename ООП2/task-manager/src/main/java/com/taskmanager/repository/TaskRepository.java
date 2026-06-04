package com.taskmanager.repository;

import com.taskmanager.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByProjectId(Long projectId);

    List<Task> findBySprintId(Long sprintId);

    List<Task> findByAssigneeId(Long assigneeId);

    List<Task> findByStatus(Task.TaskStatus status);

    @Query("SELECT t FROM Task t LEFT JOIN FETCH t.timeEntries WHERE t.id = :id")
    java.util.Optional<Task> findByIdWithTimeEntries(@Param("id") Long id);

    @Query("SELECT t FROM Task t LEFT JOIN FETCH t.commits WHERE t.id = :id")
    java.util.Optional<Task> findByIdWithCommits(@Param("id") Long id);

    @Query("SELECT t FROM Task t WHERE t.project.id = :projectId AND t.status <> 'DONE'")
    List<Task> findActiveByProjectId(@Param("projectId") Long projectId);

    @Query("SELECT COUNT(t) FROM Task t WHERE t.assignee.id = :developerId AND t.status <> 'DONE'")
    Integer countActiveTasksByDeveloper(@Param("developerId") Long developerId);
}