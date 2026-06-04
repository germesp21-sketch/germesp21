package com.taskmanager.repository;

import com.taskmanager.entity.Sprint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SprintRepository extends JpaRepository<Sprint, Long> {

    List<Sprint> findByProjectId(Long projectId);

    List<Sprint> findByStatus(Sprint.SprintStatus status);

    @Query("SELECT s FROM Sprint s LEFT JOIN FETCH s.tasks WHERE s.id = :id")
    java.util.Optional<Sprint> findByIdWithTasks(@Param("id") Long id);

    @Query("SELECT s FROM Sprint s WHERE s.project.id = :projectId AND s.status = :status")
    List<Sprint> findByProjectIdAndStatus(@Param("projectId") Long projectId, @Param("status") Sprint.SprintStatus status);
}