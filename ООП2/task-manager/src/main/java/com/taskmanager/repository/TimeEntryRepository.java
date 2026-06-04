package com.taskmanager.repository;

import com.taskmanager.entity.TimeEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface TimeEntryRepository extends JpaRepository<TimeEntry, Long> {

    List<TimeEntry> findByDeveloperId(Long developerId);

    List<TimeEntry> findByTaskId(Long taskId);

    @Query("SELECT COALESCE(SUM(te.hoursSpent), 0) FROM TimeEntry te WHERE te.task.id = :taskId")
    Double totalHoursByTaskId(@Param("taskId") Long taskId);

    @Query("SELECT COALESCE(SUM(te.hoursSpent), 0) FROM TimeEntry te WHERE te.developer.id = :developerId")
    Double totalHoursByDeveloperId(@Param("developerId") Long developerId);

    @Query("SELECT COALESCE(SUM(te.hoursSpent), 0) FROM TimeEntry te WHERE te.task.project.id = :projectId")
    Double totalHoursByProjectId(@Param("projectId") Long projectId);

    @Query("SELECT COALESCE(SUM(te.hoursSpent), 0) FROM TimeEntry te " +
           "WHERE te.task.project.id = :projectId AND te.entryDate >= :sinceDate")
    Double totalHoursByProjectSince(@Param("projectId") Long projectId, @Param("sinceDate") LocalDate sinceDate);

    @Query("SELECT te FROM TimeEntry te WHERE te.entryDate BETWEEN :start AND :end")
    List<TimeEntry> findByDateRange(@Param("start") LocalDate start, @Param("end") LocalDate end);
}