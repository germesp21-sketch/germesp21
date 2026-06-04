const API_BASE = 'http://localhost:8080/api';

async function request(url, options = {}) {
  const response = await fetch(`${API_BASE}${url}`, {
    headers: { 'Content-Type': 'application/json', ...options.headers },
    ...options,
  });
  if (!response.ok) {
    const error = await response.json().catch(() => ({ message: response.statusText }));
    throw new Error(error.message || 'Request failed');
  }
  if (response.status === 204) return null;
  return response.json();
}

// Developers
export const getDevelopers = () => request('/developers');
export const getDeveloper = (id) => request(`/developers/${id}`);
export const createDeveloper = (data) => request('/developers', { method: 'POST', body: JSON.stringify(data) });
export const updateDeveloper = (id, data) => request(`/developers/${id}`, { method: 'PUT', body: JSON.stringify(data) });
export const deleteDeveloper = (id) => request(`/developers/${id}`, { method: 'DELETE' });
export const getDeveloperWorkload = () => request('/developers/workload');

// Projects
export const getProjects = () => request('/projects');
export const getProject = (id) => request(`/projects/${id}`);
export const createProject = (data) => request('/projects', { method: 'POST', body: JSON.stringify(data) });
export const updateProject = (id, data) => request(`/projects/${id}`, { method: 'PUT', body: JSON.stringify(data) });
export const deleteProject = (id) => request(`/projects/${id}`, { method: 'DELETE' });
export const getProjectForecast = (id) => request(`/projects/${id}/forecast`);

// Sprints
export const getSprints = () => request('/sprints');
export const getSprint = (id) => request(`/sprints/${id}`);
export const getSprintsByProject = (projectId) => request(`/sprints/by-project/${projectId}`);
export const createSprint = (data) => request('/sprints', { method: 'POST', body: JSON.stringify(data) });
export const updateSprint = (id, data) => request(`/sprints/${id}`, { method: 'PUT', body: JSON.stringify(data) });
export const deleteSprint = (id) => request(`/sprints/${id}`, { method: 'DELETE' });

// Tasks
export const getTasks = () => request('/tasks');
export const getTask = (id) => request(`/tasks/${id}`);
export const getTasksByProject = (projectId) => request(`/tasks/by-project/${projectId}`);
export const getTasksBySprint = (sprintId) => request(`/tasks/by-sprint/${sprintId}`);
export const getTasksByAssignee = (assigneeId) => request(`/tasks/by-assignee/${assigneeId}`);
export const createTask = (data) => request('/tasks', { method: 'POST', body: JSON.stringify(data) });
export const updateTask = (id, data) => request(`/tasks/${id}`, { method: 'PUT', body: JSON.stringify(data) });
export const deleteTask = (id) => request(`/tasks/${id}`, { method: 'DELETE' });
export const getTaskTimeSummary = (id) => request(`/tasks/${id}/time-summary`);

// Commits
export const getCommits = () => request('/commits');
export const getCommitsByTask = (taskId) => request(`/commits/by-task/${taskId}`);
export const getCommitsByDeveloper = (devId) => request(`/commits/by-developer/${devId}`);
export const createCommit = (data) => request('/commits', { method: 'POST', body: JSON.stringify(data) });
export const deleteCommit = (id) => request(`/commits/${id}`, { method: 'DELETE' });

// Time Entries
export const getTimeEntries = () => request('/time-entries');
export const getTimeEntriesByTask = (taskId) => request(`/time-entries/by-task/${taskId}`);
export const getTimeEntriesByDeveloper = (devId) => request(`/time-entries/by-developer/${devId}`);
export const createTimeEntry = (data) => request('/time-entries', { method: 'POST', body: JSON.stringify(data) });
export const deleteTimeEntry = (id) => request(`/time-entries/${id}`, { method: 'DELETE' });