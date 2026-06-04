-- Database schema for IT Task Management System
-- This file is for reference. Hibernate ddl-auto=update will create tables automatically.

CREATE TABLE IF NOT EXISTS developers (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    qualification_level VARCHAR(20) NOT NULL CHECK (qualification_level IN ('JUNIOR', 'MIDDLE', 'SENIOR', 'LEAD')),
    employment_percentage INTEGER NOT NULL DEFAULT 100 CHECK (employment_percentage >= 0 AND employment_percentage <= 100),
    hourly_rate DOUBLE PRECISION
);

CREATE TABLE IF NOT EXISTS projects (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    start_date DATE,
    end_date DATE,
    estimated_hours DOUBLE PRECISION,
    status VARCHAR(20) NOT NULL CHECK (status IN ('PLANNING', 'ACTIVE', 'COMPLETED', 'ON_HOLD', 'CANCELLED'))
);

CREATE TABLE IF NOT EXISTS sprints (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    goal TEXT,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    duration_days INTEGER,
    status VARCHAR(20) NOT NULL CHECK (status IN ('PLANNING', 'ACTIVE', 'COMPLETED')),
    project_id BIGINT NOT NULL REFERENCES projects(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS tasks (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    priority VARCHAR(20) NOT NULL CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    complexity VARCHAR(20) NOT NULL CHECK (complexity IN ('TRIVIAL', 'EASY', 'MEDIUM', 'HARD', 'COMPLEX', 'EPIC')),
    status VARCHAR(20) NOT NULL CHECK (status IN ('BACKLOG', 'TODO', 'IN_PROGRESS', 'REVIEW', 'DONE')),
    story_points INTEGER,
    deadline DATE,
    estimated_hours DOUBLE PRECISION,
    project_id BIGINT NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    sprint_id BIGINT REFERENCES sprints(id) ON DELETE SET NULL,
    assignee_id BIGINT REFERENCES developers(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS commits (
    id BIGSERIAL PRIMARY KEY,
    commit_hash VARCHAR(255) NOT NULL UNIQUE,
    message TEXT NOT NULL,
    commit_date TIMESTAMP NOT NULL,
    lines_added INTEGER DEFAULT 0,
    lines_removed INTEGER DEFAULT 0,
    files_changed INTEGER DEFAULT 0,
    developer_id BIGINT NOT NULL REFERENCES developers(id) ON DELETE CASCADE,
    task_id BIGINT NOT NULL REFERENCES tasks(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS time_entries (
    id BIGSERIAL PRIMARY KEY,
    hours_spent DOUBLE PRECISION NOT NULL,
    entry_date DATE NOT NULL,
    description TEXT,
    developer_id BIGINT NOT NULL REFERENCES developers(id) ON DELETE CASCADE,
    task_id BIGINT NOT NULL REFERENCES tasks(id) ON DELETE CASCADE
);

-- Indexes for performance
CREATE INDEX IF NOT EXISTS idx_sprint_project ON sprints(project_id);
CREATE INDEX IF NOT EXISTS idx_task_project ON tasks(project_id);
CREATE INDEX IF NOT EXISTS idx_task_sprint ON tasks(sprint_id);
CREATE INDEX IF NOT EXISTS idx_task_assignee ON tasks(assignee_id);
CREATE INDEX IF NOT EXISTS idx_commit_developer ON commits(developer_id);
CREATE INDEX IF NOT EXISTS idx_commit_task ON commits(task_id);
CREATE INDEX IF NOT EXISTS idx_time_entry_developer ON time_entries(developer_id);
CREATE INDEX IF NOT EXISTS idx_time_entry_task ON time_entries(task_id);
CREATE INDEX IF NOT EXISTS idx_time_entry_date ON time_entries(entry_date);