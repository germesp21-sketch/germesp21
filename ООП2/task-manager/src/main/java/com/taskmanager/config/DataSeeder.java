package com.taskmanager.config;

import com.taskmanager.entity.*;
import com.taskmanager.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final DeveloperRepository developerRepository;
    private final ProjectRepository projectRepository;
    private final SprintRepository sprintRepository;
    private final TaskRepository taskRepository;
    private final CommitRepository commitRepository;
    private final TimeEntryRepository timeEntryRepository;

    @Override
    public void run(String... args) {
        if (developerRepository.count() > 0) {
            log.info("Database already contains data, skipping seeding");
            return;
        }

        log.info("Seeding database with test data...");

        // Create Developers
        Developer dev1 = developerRepository.save(Developer.builder()
                .name("Иван Петров").email("ivan@team.com")
                .qualificationLevel(Developer.QualificationLevel.SENIOR)
                .employmentPercentage(100).hourlyRate(50.0).build());

        Developer dev2 = developerRepository.save(Developer.builder()
                .name("Мария Сидорова").email("maria@team.com")
                .qualificationLevel(Developer.QualificationLevel.MIDDLE)
                .employmentPercentage(100).hourlyRate(35.0).build());

        Developer dev3 = developerRepository.save(Developer.builder()
                .name("Алексей Иванов").email("alex@team.com")
                .qualificationLevel(Developer.QualificationLevel.JUNIOR)
                .employmentPercentage(80).hourlyRate(20.0).build());

        Developer dev4 = developerRepository.save(Developer.builder()
                .name("Елена Козлова").email("elena@team.com")
                .qualificationLevel(Developer.QualificationLevel.LEAD)
                .employmentPercentage(100).hourlyRate(65.0).build());

        // Create Projects
        Project project1 = projectRepository.save(Project.builder()
                .name("Веб-портал клиентов").description("Разработка клиентского веб-портала для банка")
                .startDate(LocalDate.now().minusDays(60)).endDate(LocalDate.now().plusDays(90))
                .estimatedHours(1200.0).status(Project.ProjectStatus.ACTIVE).build());

        Project project2 = projectRepository.save(Project.builder()
                .name("Мобильное приложение").description("Мобильное приложение для интернет-магазина")
                .startDate(LocalDate.now().minusDays(30)).endDate(LocalDate.now().plusDays(60))
                .estimatedHours(800.0).status(Project.ProjectStatus.ACTIVE).build());

        // Create Sprints
        Sprint sprint1 = sprintRepository.save(Sprint.builder()
                .name("Спринт 1").goal("Базовый функционал портала")
                .startDate(LocalDate.now().minusDays(60)).endDate(LocalDate.now().minusDays(30))
                .status(Sprint.SprintStatus.COMPLETED).project(project1).build());

        Sprint sprint2 = sprintRepository.save(Sprint.builder()
                .name("Спринт 2").goal("Авторизация и профили")
                .startDate(LocalDate.now().minusDays(30)).endDate(LocalDate.now().minusDays(5))
                .status(Sprint.SprintStatus.COMPLETED).project(project1).build());

        Sprint sprint3 = sprintRepository.save(Sprint.builder()
                .name("Спринт 3").goal("Платежный модуль")
                .startDate(LocalDate.now().minusDays(5)).endDate(LocalDate.now().plusDays(25))
                .status(Sprint.SprintStatus.ACTIVE).project(project1).build());

        Sprint sprint4 = sprintRepository.save(Sprint.builder()
                .name("Спринт 1").goal("MVP мобильного приложения")
                .startDate(LocalDate.now().minusDays(30)).endDate(LocalDate.now().plusDays(30))
                .status(Sprint.SprintStatus.ACTIVE).project(project2).build());

        // Create Tasks
        Task task1 = taskRepository.save(Task.builder()
                .title("Разработка REST API").description("Создать REST API для портала")
                .priority(Task.TaskPriority.HIGH).complexity(Task.TaskComplexity.HARD)
                .status(Task.TaskStatus.DONE).storyPoints(8).deadline(LocalDate.now().minusDays(35))
                .estimatedHours(80.0).project(project1).sprint(sprint1).assignee(dev1).build());

        Task task2 = taskRepository.save(Task.builder()
                .title("Верстка главной страницы").description("HTML/CSS верстка главной страницы")
                .priority(Task.TaskPriority.MEDIUM).complexity(Task.TaskComplexity.MEDIUM)
                .status(Task.TaskStatus.DONE).storyPoints(5).deadline(LocalDate.now().minusDays(30))
                .estimatedHours(40.0).project(project1).sprint(sprint1).assignee(dev3).build());

        Task task3 = taskRepository.save(Task.builder()
                .title("Регистрация пользователей").description("Модуль регистрации и входа")
                .priority(Task.TaskPriority.CRITICAL).complexity(Task.TaskComplexity.MEDIUM)
                .status(Task.TaskStatus.IN_PROGRESS).storyPoints(5).deadline(LocalDate.now().plusDays(10))
                .estimatedHours(50.0).project(project1).sprint(sprint2).assignee(dev2).build());

        Task task4 = taskRepository.save(Task.builder()
                .title("Интеграция платежной системы").description("Подключение платежного шлюза")
                .priority(Task.TaskPriority.CRITICAL).complexity(Task.TaskComplexity.COMPLEX)
                .status(Task.TaskStatus.TODO).storyPoints(13).deadline(LocalDate.now().plusDays(30))
                .estimatedHours(120.0).project(project1).sprint(sprint3).assignee(dev1).build());

        Task task5 = taskRepository.save(Task.builder()
                .title("Тестирование API").description("Написание тестов для REST API")
                .priority(Task.TaskPriority.MEDIUM).complexity(Task.TaskComplexity.EASY)
                .status(Task.TaskStatus.REVIEW).storyPoints(3).deadline(LocalDate.now().plusDays(5))
                .estimatedHours(30.0).project(project1).sprint(sprint2).assignee(dev3).build());

        Task task6 = taskRepository.save(Task.builder()
                .title("UI для каталога товаров").description("Экран каталога в мобильном приложении")
                .priority(Task.TaskPriority.HIGH).complexity(Task.TaskComplexity.MEDIUM)
                .status(Task.TaskStatus.IN_PROGRESS).storyPoints(8).deadline(LocalDate.now().plusDays(20))
                .estimatedHours(60.0).project(project2).sprint(sprint4).assignee(dev2).build());

        Task task7 = taskRepository.save(Task.builder()
                .title("Корзина и оформление заказа").description("Модуль корзины покупок")
                .priority(Task.TaskPriority.HIGH).complexity(Task.TaskComplexity.HARD)
                .status(Task.TaskStatus.BACKLOG).storyPoints(8).deadline(LocalDate.now().plusDays(40))
                .estimatedHours(70.0).project(project2).sprint(sprint4).assignee(dev1).build());

        // Create Commits
        commitRepository.save(Commit.builder()
                .commitHash("a1b2c3d4").message("Initial API structure")
                .commitDate(LocalDateTime.now().minusDays(55))
                .linesAdded(1500).linesRemoved(0).filesChanged(25)
                .developer(dev1).task(task1).build());

        commitRepository.save(Commit.builder()
                .commitHash("e5f6g7h8").message("Added user endpoints")
                .commitDate(LocalDateTime.now().minusDays(50))
                .linesAdded(800).linesRemoved(200).filesChanged(10)
                .developer(dev1).task(task1).build());

        commitRepository.save(Commit.builder()
                .commitHash("i9j0k1l2").message("Home page layout")
                .commitDate(LocalDateTime.now().minusDays(45))
                .linesAdded(600).linesRemoved(50).filesChanged(8)
                .developer(dev3).task(task2).build());

        commitRepository.save(Commit.builder()
                .commitHash("m3n4o5p6").message("Registration form validation")
                .commitDate(LocalDateTime.now().minusDays(20))
                .linesAdded(400).linesRemoved(100).filesChanged(6)
                .developer(dev2).task(task3).build());

        // Create Time Entries
        timeEntryRepository.save(TimeEntry.builder()
                .hoursSpent(8.0).entryDate(LocalDate.now().minusDays(55))
                .description("API design and setup").developer(dev1).task(task1).build());

        timeEntryRepository.save(TimeEntry.builder()
                .hoursSpent(6.0).entryDate(LocalDate.now().minusDays(54))
                .description("User model implementation").developer(dev1).task(task1).build());

        timeEntryRepository.save(TimeEntry.builder()
                .hoursSpent(4.0).entryDate(LocalDate.now().minusDays(50))
                .description("Code review").developer(dev4).task(task1).build());

        timeEntryRepository.save(TimeEntry.builder()
                .hoursSpent(7.0).entryDate(LocalDate.now().minusDays(45))
                .description("Home page HTML/CSS").developer(dev3).task(task2).build());

        timeEntryRepository.save(TimeEntry.builder()
                .hoursSpent(5.0).entryDate(LocalDate.now().minusDays(44))
                .description("Responsive fixes").developer(dev3).task(task2).build());

        timeEntryRepository.save(TimeEntry.builder()
                .hoursSpent(6.0).entryDate(LocalDate.now().minusDays(15))
                .description("Registration logic").developer(dev2).task(task3).build());

        timeEntryRepository.save(TimeEntry.builder()
                .hoursSpent(4.0).entryDate(LocalDate.now().minusDays(10))
                .description("Login form").developer(dev2).task(task3).build());

        timeEntryRepository.save(TimeEntry.builder()
                .hoursSpent(3.0).entryDate(LocalDate.now().minusDays(5))
                .description("Payment gateway research").developer(dev1).task(task4).build());

        timeEntryRepository.save(TimeEntry.builder()
                .hoursSpent(6.0).entryDate(LocalDate.now().minusDays(3))
                .description("Catalog screen UI").developer(dev2).task(task6).build());

        timeEntryRepository.save(TimeEntry.builder()
                .hoursSpent(5.0).entryDate(LocalDate.now().minusDays(2))
                .description("API test writing").developer(dev3).task(task5).build());

        log.info("Database seeded successfully with test data!");
    }
}