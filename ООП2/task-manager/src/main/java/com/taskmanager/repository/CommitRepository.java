package com.taskmanager.repository;

import com.taskmanager.entity.Commit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CommitRepository extends JpaRepository<Commit, Long> {

    List<Commit> findByDeveloperId(Long developerId);

    List<Commit> findByTaskId(Long taskId);

    @Query("SELECT COUNT(c) FROM Commit c WHERE c.task.id = :taskId")
    Integer countByTaskId(@Param("taskId") Long taskId);

    @Query("SELECT COALESCE(SUM(c.linesAdded), 0) FROM Commit c WHERE c.developer.id = :developerId")
    Integer totalLinesAddedByDeveloper(@Param("developerId") Long developerId);
}