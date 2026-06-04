package com.taskmanager.repository;

import com.taskmanager.entity.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    @Query("SELECT d FROM Developer d LEFT JOIN FETCH d.tasks WHERE d.id = :id")
    java.util.Optional<Developer> findByIdWithTasks(Long id);

    @Query("SELECT d FROM Developer d ORDER BY d.employmentPercentage DESC")
    List<Developer> findAllOrderByEmployment();

    @Query("SELECT d FROM Developer d WHERE d.qualificationLevel = :level")
    List<Developer> findByQualificationLevel(Developer.QualificationLevel level);
}