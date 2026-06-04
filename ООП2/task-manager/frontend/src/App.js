import React, { useState, useEffect } from 'react';
import './App.css';
import * as api from './api';

function App() {
  const [activeTab, setActiveTab] = useState('dashboard');
  const [developers, setDevelopers] = useState([]);
  const [projects, setProjects] = useState([]);
  const [sprints, setSprints] = useState([]);
  const [tasks, setTasks] = useState([]);
  const [commits, setCommits] = useState([]);
  const [timeEntries, setTimeEntries] = useState([]);
  const [workload, setWorkload] = useState([]);
  const [forecast, setForecast] = useState(null);
  const [timeSummary, setTimeSummary] = useState(null);
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(false);

  // Form states
  const emptyDev = { name: '', email: '', qualificationLevel: 'JUNIOR', employmentPercentage: 100, hourlyRate: 0 };
  const emptyProject = { name: '', description: '', startDate: '', endDate: '', estimatedHours: 0, status: 'PLANNING' };
  const emptySprint = { name: '', goal: '', startDate: '', endDate: '', status: 'PLANNING', projectId: '' };
  const emptyTask = { title: '', description: '', priority: 'MEDIUM', complexity: 'MEDIUM', status: 'BACKLOG', storyPoints: 0, deadline: '', estimatedHours: 0, projectId: '', sprintId: '', assigneeId: '' };
  const emptyCommit = { commitHash: '', message: '', commitDate: '', linesAdded: 0, linesRemoved: 0, filesChanged: 0, developerId: '', taskId: '' };
  const emptyTimeEntry = { hoursSpent: 0, entryDate: '', description: '', developerId: '', taskId: '' };

  const [devForm, setDevForm] = useState(emptyDev);
  const [projectForm, setProjectForm] = useState(emptyProject);
  const [sprintForm, setSprintForm] = useState(emptySprint);
  const [taskForm, setTaskForm] = useState(emptyTask);
  const [commitForm, setCommitForm] = useState(emptyCommit);
  const [timeEntryForm, setTimeEntryForm] = useState(emptyTimeEntry);
  const [editingId, setEditingId] = useState(null);

  useEffect(() => { loadData(); }, []);

  async function loadData() {
    setLoading(true); setError(null);
    try {
      const [devs, projs, sprintsData, tasksData, commitsData, entries] = await Promise.all([
        api.getDevelopers(), api.getProjects(), api.getSprints(),
        api.getTasks(), api.getCommits(), api.getTimeEntries()
      ]);
      setDevelopers(devs); setProjects(projs); setSprints(sprintsData);
      setTasks(tasksData); setCommits(commitsData); setTimeEntries(entries);
    } catch (e) { setError(e.message); }
    finally { setLoading(false); }
  }

  async function loadWorkload() {
    try { setWorkload(await api.getDeveloperWorkload()); } catch (e) { setError(e.message); }
  }

  async function loadForecast(id) {
    try { setForecast(await api.getProjectForecast(id)); } catch (e) { setError(e.message); }
  }

  async function loadTimeSummary(id) {
    try { setTimeSummary(await api.getTaskTimeSummary(id)); } catch (e) { setError(e.message); }
  }

  // CRUD handlers
  async function handleCreate(apiFunc, data, resetForm, loadFunc) {
    try { await apiFunc(data); resetForm(); await loadFunc(); } catch (e) { setError(e.message); }
  }

  async function handleUpdate(apiFunc, id, data, resetForm, loadFunc) {
    try { await apiFunc(id, data); setEditingId(null); resetForm(); await loadFunc(); } catch (e) { setError(e.message); }
  }

  async function handleDelete(apiFunc, id, loadFunc) {
    if (!window.confirm('Удалить запись?')) return;
    try { await apiFunc(id); await loadFunc(); } catch (e) { setError(e.message); }
  }

  function startEdit(item, setForm, setId) {
    setForm({ ...item }); setId(item.id);
  }

  const tabs = [
    { id: 'dashboard', label: '📊 Дашборд' },
    { id: 'developers', label: '👨‍💻 Разработчики' },
    { id: 'projects', label: '📁 Проекты' },
    { id: 'sprints', label: '🏃 Спринты' },
    { id: 'tasks', label: '📋 Задачи' },
    { id: 'commits', label: '🔀 Коммиты' },
    { id: 'time', label: '⏱ Время' },
  ];

  return (
    <div className="app">
      <header className="header">
        <h1>IT Task Manager — Система учета задач</h1>
        <nav className="tabs">
          {tabs.map(t => (
            <button key={t.id} className={`tab ${activeTab === t.id ? 'active' : ''}`}
              onClick={() => { setActiveTab(t.id); setError(null); if (t.id === 'dashboard') loadWorkload(); }}>
              {t.label}
            </button>
          ))}
        </nav>
      </header>

      {error && <div className="error-banner" onClick={() => setError(null)}>❌ {error}</div>}
      {loading && <div className="loading">Загрузка...</div>}

      <main className="content">
        {activeTab === 'dashboard' && <DashboardTab projects={projects} tasks={tasks} developers={developers}
          workload={workload} forecast={forecast} loadForecast={loadForecast}
          timeSummary={timeSummary} loadTimeSummary={loadTimeSummary} />}
        {activeTab === 'developers' && <DevelopersTab developers={developers} form={devForm} setForm={setDevForm}
          editingId={editingId} setEditingId={setEditingId} startEdit={(item) => startEdit(item, setDevForm, setEditingId)}
          onCreate={() => handleCreate(api.createDeveloper, devForm, () => setDevForm(emptyDev), loadData)}
          onUpdate={() => handleUpdate(api.updateDeveloper, editingId, devForm, () => setDevForm(emptyDev), loadData)}
          onDelete={(id) => handleDelete(api.deleteDeveloper, id, loadData)} />}
        {activeTab === 'projects' && <ProjectsTab projects={projects} form={projectForm} setForm={setProjectForm}
          editingId={editingId} setEditingId={setEditingId} startEdit={(item) => startEdit(item, setProjectForm, setEditingId)}
          onCreate={() => handleCreate(api.createProject, projectForm, () => setProjectForm(emptyProject), loadData)}
          onUpdate={() => handleUpdate(api.updateProject, editingId, projectForm, () => setProjectForm(emptyProject), loadData)}
          onDelete={(id) => handleDelete(api.deleteProject, id, loadData)} />}
        {activeTab === 'sprints' && <SprintsTab sprints={sprints} projects={projects} form={sprintForm} setForm={setSprintForm}
          editingId={editingId} setEditingId={setEditingId} startEdit={(item) => startEdit(item, setSprintForm, setEditingId)}
          onCreate={() => handleCreate(api.createSprint, sprintForm, () => setSprintForm(emptySprint), loadData)}
          onUpdate={() => handleUpdate(api.updateSprint, editingId, sprintForm, () => setSprintForm(emptySprint), loadData)}
          onDelete={(id) => handleDelete(api.deleteSprint, id, loadData)} />}
        {activeTab === 'tasks' && <TasksTab tasks={tasks} projects={projects} sprints={sprints} developers={developers}
          form={taskForm} setForm={setTaskForm} editingId={editingId} setEditingId={setEditingId}
          startEdit={(item) => startEdit(item, setTaskForm, setEditingId)}
          onCreate={() => handleCreate(api.createTask, taskForm, () => setTaskForm(emptyTask), loadData)}
          onUpdate={() => handleUpdate(api.updateTask, editingId, taskForm, () => setTaskForm(emptyTask), loadData)}
          onDelete={(id) => handleDelete(api.deleteTask, id, loadData)} />}
        {activeTab === 'commits' && <CommitsTab commits={commits} developers={developers} tasks={tasks}
          form={commitForm} setForm={setCommitForm}
          onCreate={() => handleCreate(api.createCommit, commitForm, () => setCommitForm(emptyCommit), loadData)}
          onDelete={(id) => handleDelete(api.deleteCommit, id, loadData)} />}
        {activeTab === 'time' && <TimeTab entries={timeEntries} developers={developers} tasks={tasks}
          form={timeEntryForm} setForm={setTimeEntryForm}
          onCreate={() => handleCreate(api.createTimeEntry, timeEntryForm, () => setTimeEntryForm(emptyTimeEntry), loadData)}
          onDelete={(id) => handleDelete(api.deleteTimeEntry, id, loadData)} />}
      </main>
    </div>
  );
}

// ============ DASHBOARD ============
function DashboardTab({ projects, tasks, developers, workload, forecast, loadForecast, timeSummary, loadTimeSummary }) {
  const [selectedProject, setSelectedProject] = useState('');
  const [selectedTask, setSelectedTask] = useState('');

  useEffect(() => { if (workload.length === 0) loadForecastForAll(); }, []);

  async function loadForecastForAll() {
    // workload is loaded in parent
  }

  return (
    <div className="dashboard">
      <div className="stats-grid">
        <div className="stat-card"><h3>📁 Проекты</h3><p className="stat-number">{projects.length}</p></div>
        <div className="stat-card"><h3>📋 Задачи</h3><p className="stat-number">{tasks.length}</p>
          <small>Активных: {tasks.filter(t => t.status !== 'DONE').length}</small></div>
        <div className="stat-card"><h3>👨‍💻 Разработчики</h3><p className="stat-number">{developers.length}</p></div>
        <div className="stat-card"><h3>🔀 Коммиты</h3><p className="stat-number">{tasks.reduce((s, t) => s + (t.storyPoints || 0), 0)} SP</p></div>
      </div>

      <div className="analytics-section">
        <h2>📈 Прогноз завершения проекта</h2>
        <select value={selectedProject} onChange={e => { setSelectedProject(e.target.value); if (e.target.value) loadForecast(e.target.value); }}>
          <option value="">Выберите проект</option>
          {projects.map(p => <option key={p.id} value={p.id}>{p.name}</option>)}
        </select>
        {forecast && (
          <div className="forecast-card">
            <h3>{forecast.projectName}</h3>
            <div className="forecast-grid">
              <div><strong>Оценено:</strong> {forecast.totalEstimatedHours} ч</div>
              <div><strong>Затрачено:</strong> {forecast.totalHoursSpent} ч</div>
              <div><strong>Выполнено:</strong> {forecast.completedPercentage}%</div>
              <div><strong>Скорость:</strong> {forecast.teamVelocityHoursPerDay} ч/день</div>
              <div><strong>Осталось дней:</strong> {forecast.estimatedDaysRemaining}</div>
              <div><strong>Прогноз:</strong> {forecast.predictedEndDate}</div>
            </div>
          </div>
        )}
      </div>

      <div className="analytics-section">
        <h2>⏱ Сводка по задаче</h2>
        <select value={selectedTask} onChange={e => { setSelectedTask(e.target.value); if (e.target.value) loadTimeSummary(e.target.value); }}>
          <option value="">Выберите задачу</option>
          {tasks.map(t => <option key={t.id} value={t.id}>{t.title}</option>)}
        </select>
        {timeSummary && (
          <div className="forecast-card">
            <h3>{timeSummary.taskTitle}</h3>
            <div className="forecast-grid">
              <div><strong>Затрачено часов:</strong> {timeSummary.totalHoursSpent}</div>
              <div><strong>Оценено:</strong> {timeSummary.estimatedHours} ч</div>
              <div><strong>Осталось:</strong> {timeSummary.hoursRemaining} ч</div>
              <div><strong>Коммитов:</strong> {timeSummary.totalCommits}</div>
            </div>
          </div>
        )}
      </div>

      <div className="analytics-section">
        <h2>🔥 Загруженность разработчиков</h2>
        <table className="data-table">
          <thead><tr><th>Разработчик</th><th>Уровень</th><th>Занятость</th><th>Часов</th><th>Активных задач</th><th>Загрузка</th></tr></thead>
          <tbody>
            {workload.map(w => (
              <tr key={w.developerId}>
                <td>{w.developerName}</td>
                <td><span className={`badge badge-${w.qualificationLevel.toLowerCase()}`}>{w.qualificationLevel}</span></td>
                <td>{w.employmentPercentage}%</td>
                <td>{w.totalHoursLogged}</td>
                <td>{w.activeTasksCount}</td>
                <td>
                  <div className="progress-bar">
                    <div className="progress-fill" style={{ width: Math.min(w.workloadPercentage, 100) + '%', background: w.workloadPercentage > 80 ? '#e74c3c' : w.workloadPercentage > 50 ? '#f39c12' : '#2ecc71' }}></div>
                    <span>{w.workloadPercentage}%</span>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}

// ============ DEVELOPERS ============
function DevelopersTab({ developers, form, setForm, editingId, setEditingId, startEdit, onCreate, onUpdate, onDelete }) {
  return (
    <div className="crud-section">
      <h2>{editingId ? '✏️ Редактировать разработчика' : '➕ Добавить разработчика'}</h2>
      <div className="form-row">
        <input placeholder="Имя" value={form.name} onChange={e => setForm({...form, name: e.target.value})} />
        <input placeholder="Email" value={form.email} onChange={e => setForm({...form, email: e.target.value})} />
        <select value={form.qualificationLevel} onChange={e => setForm({...form, qualificationLevel: e.target.value})}>
          <option value="JUNIOR">Junior</option><option value="MIDDLE">Middle</option>
          <option value="SENIOR">Senior</option><option value="LEAD">Lead</option>
        </select>
        <input type="number" placeholder="Занятость %" value={form.employmentPercentage} onChange={e => setForm({...form, employmentPercentage: +e.target.value})} />
        <input type="number" placeholder="Ставка $" value={form.hourlyRate} onChange={e => setForm({...form, hourlyRate: +e.target.value})} />
        {editingId ? (
          <button className="btn-update" onClick={onUpdate}>Обновить</button>
        ) : (
          <button className="btn-create" onClick={onCreate}>Создать</button>
        )}
        {editingId && <button className="btn-cancel" onClick={() => { setEditingId(null); setForm({ name: '', email: '', qualificationLevel: 'JUNIOR', employmentPercentage: 100, hourlyRate: 0 }); }}>Отмена</button>}
      </div>
      <table className="data-table">
        <thead><tr><th>ID</th><th>Имя</th><th>Email</th><th>Уровень</th><th>Занятость</th><th>Ставка</th><th>Действия</th></tr></thead>
        <tbody>
          {developers.map(d => (
            <tr key={d.id}>
              <td>{d.id}</td><td>{d.name}</td><td>{d.email}</td>
              <td><span className={`badge badge-${d.qualificationLevel.toLowerCase()}`}>{d.qualificationLevel}</span></td>
              <td>{d.employmentPercentage}%</td><td>${d.hourlyRate}</td>
              <td><button className="btn-edit" onClick={() => startEdit(d)}>✏️</button>
                <button className="btn-delete" onClick={() => onDelete(d.id)}>🗑️</button></td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

// ============ PROJECTS ============
function ProjectsTab({ projects, form, setForm, editingId, setEditingId, startEdit, onCreate, onUpdate, onDelete }) {
  return (
    <div className="crud-section">
      <h2>{editingId ? '✏️ Редактировать проект' : '➕ Добавить проект'}</h2>
      <div className="form-row">
        <input placeholder="Название" value={form.name} onChange={e => setForm({...form, name: e.target.value})} />
        <input placeholder="Описание" value={form.description} onChange={e => setForm({...form, description: e.target.value})} />
        <input type="date" value={form.startDate} onChange={e => setForm({...form, startDate: e.target.value})} />
        <input type="date" value={form.endDate} onChange={e => setForm({...form, endDate: e.target.value})} />
        <input type="number" placeholder="Часов" value={form.estimatedHours} onChange={e => setForm({...form, estimatedHours: +e.target.value})} />
        <select value={form.status} onChange={e => setForm({...form, status: e.target.value})}>
          <option value="PLANNING">Планирование</option><option value="ACTIVE">Активен</option>
          <option value="COMPLETED">Завершен</option><option value="ON_HOLD">Приостановлен</option>
          <option value="CANCELLED">Отменен</option>
        </select>
        {editingId ? <button className="btn-update" onClick={onUpdate}>Обновить</button> :
          <button className="btn-create" onClick={onCreate}>Создать</button>}
        {editingId && <button className="btn-cancel" onClick={() => { setEditingId(null); setForm({ name: '', description: '', startDate: '', endDate: '', estimatedHours: 0, status: 'PLANNING' }); }}>Отмена</button>}
      </div>
      <table className="data-table">
        <thead><tr><th>ID</th><th>Название</th><th>Статус</th><th>Начало</th><th>Конец</th><th>Часов</th><th>Действия</th></tr></thead>
        <tbody>
          {projects.map(p => (
            <tr key={p.id}>
              <td>{p.id}</td><td>{p.name}</td>
              <td><span className={`badge badge-${p.status.toLowerCase()}`}>{p.status}</span></td>
              <td>{p.startDate}</td><td>{p.endDate}</td><td>{p.estimatedHours}</td>
              <td><button className="btn-edit" onClick={() => startEdit(p)}>✏️</button>
                <button className="btn-delete" onClick={() => onDelete(p.id)}>🗑️</button></td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

// ============ SPRINTS ============
function SprintsTab({ sprints, projects, form, setForm, editingId, setEditingId, startEdit, onCreate, onUpdate, onDelete }) {
  return (
    <div className="crud-section">
      <h2>{editingId ? '✏️ Редактировать спринт' : '➕ Добавить спринт'}</h2>
      <div className="form-row">
        <input placeholder="Название" value={form.name} onChange={e => setForm({...form, name: e.target.value})} />
        <input placeholder="Цель" value={form.goal} onChange={e => setForm({...form, goal: e.target.value})} />
        <input type="date" value={form.startDate} onChange={e => setForm({...form, startDate: e.target.value})} />
        <input type="date" value={form.endDate} onChange={e => setForm({...form, endDate: e.target.value})} />
        <select value={form.status} onChange={e => setForm({...form, status: e.target.value})}>
          <option value="PLANNING">Планирование</option><option value="ACTIVE">Активен</option>
          <option value="COMPLETED">Завершен</option>
        </select>
        <select value={form.projectId} onChange={e => setForm({...form, projectId: e.target.value})}>
          <option value="">Выберите проект</option>
          {projects.map(p => <option key={p.id} value={p.id}>{p.name}</option>)}
        </select>
        {editingId ? <button className="btn-update" onClick={onUpdate}>Обновить</button> :
          <button className="btn-create" onClick={onCreate}>Создать</button>}
        {editingId && <button className="btn-cancel" onClick={() => { setEditingId(null); setForm({ name: '', goal: '', startDate: '', endDate: '', status: 'PLANNING', projectId: '' }); }}>Отмена</button>}
      </div>
      <table className="data-table">
        <thead><tr><th>ID</th><th>Название</th><th>Проект</th><th>Цель</th><th>Длит.</th><th>Статус</th><th>Действия</th></tr></thead>
        <tbody>
          {sprints.map(s => (
            <tr key={s.id}>
              <td>{s.id}</td><td>{s.name}</td><td>{s.projectId}</td><td>{s.goal}</td>
              <td>{s.durationDays} дн.</td>
              <td><span className={`badge badge-${s.status.toLowerCase()}`}>{s.status}</span></td>
              <td><button className="btn-edit" onClick={() => startEdit(s)}>✏️</button>
                <button className="btn-delete" onClick={() => onDelete(s.id)}>🗑️</button></td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

// ============ TASKS ============
function TasksTab({ tasks, projects, sprints, developers, form, setForm, editingId, setEditingId, startEdit, onCreate, onUpdate, onDelete }) {
  return (
    <div className="crud-section">
      <h2>{editingId ? '✏️ Редактировать задачу' : '➕ Добавить задачу'}</h2>
      <div className="form-row form-grid">
        <input placeholder="Название" value={form.title} onChange={e => setForm({...form, title: e.target.value})} />
        <input placeholder="Описание" value={form.description} onChange={e => setForm({...form, description: e.target.value})} />
        <select value={form.priority} onChange={e => setForm({...form, priority: e.target.value})}>
          <option value="LOW">Низкий</option><option value="MEDIUM">Средний</option>
          <option value="HIGH">Высокий</option><option value="CRITICAL">Критичный</option>
        </select>
        <select value={form.complexity} onChange={e => setForm({...form, complexity: e.target.value})}>
          <option value="TRIVIAL">Тривиальная</option><option value="EASY">Легкая</option>
          <option value="MEDIUM">Средняя</option><option value="HARD">Сложная</option>
          <option value="COMPLEX">Комплексная</option><option value="EPIC">Эпик</option>
        </select>
        <select value={form.status} onChange={e => setForm({...form, status: e.target.value})}>
          <option value="BACKLOG">Бэклог</option><option value="TODO">К выполнению</option>
          <option value="IN_PROGRESS">В работе</option><option value="REVIEW">Ревью</option>
          <option value="DONE">Готово</option>
        </select>
        <input type="number" placeholder="Story Points" value={form.storyPoints} onChange={e => setForm({...form, storyPoints: +e.target.value})} />
        <input type="date" value={form.deadline} onChange={e => setForm({...form, deadline: e.target.value})} />
        <input type="number" placeholder="Часов" value={form.estimatedHours} onChange={e => setForm({...form, estimatedHours: +e.target.value})} />
        <select value={form.projectId} onChange={e => setForm({...form, projectId: e.target.value})}>
          <option value="">Проект</option>{projects.map(p => <option key={p.id} value={p.id}>{p.name}</option>)}
        </select>
        <select value={form.sprintId} onChange={e => setForm({...form, sprintId: e.target.value})}>
          <option value="">Спринт</option>{sprints.map(s => <option key={s.id} value={s.id}>{s.name}</option>)}
        </select>
        <select value={form.assigneeId} onChange={e => setForm({...form, assigneeId: e.target.value})}>
          <option value="">Исполнитель</option>{developers.map(d => <option key={d.id} value={d.id}>{d.name}</option>)}
        </select>
        {editingId ? <button className="btn-update" onClick={onUpdate}>Обновить</button> :
          <button className="btn-create" onClick={onCreate}>Создать</button>}
        {editingId && <button className="btn-cancel" onClick={() => { setEditingId(null); setForm({ title: '', description: '', priority: 'MEDIUM', complexity: 'MEDIUM', status: 'BACKLOG', storyPoints: 0, deadline: '', estimatedHours: 0, projectId: '', sprintId: '', assigneeId: '' }); }}>Отмена</button>}
      </div>
      <table className="data-table">
        <thead><tr><th>ID</th><th>Название</th><th>Приоритет</th><th>Сложность</th><th>Статус</th><th>SP</th><th>Дедлайн</th><th>Проект</th><th>Действия</th></tr></thead>
        <tbody>
          {tasks.map(t => (
            <tr key={t.id}>
              <td>{t.id}</td><td>{t.title}</td>
              <td><span className={`badge badge-${t.priority.toLowerCase()}`}>{t.priority}</span></td>
              <td>{t.complexity}</td>
              <td><span className={`badge badge-${t.status.toLowerCase()}`}>{t.status}</span></td>
              <td>{t.storyPoints}</td><td>{t.deadline}</td><td>{t.projectId}</td>
              <td><button className="btn-edit" onClick={() => startEdit(t)}>✏️</button>
                <button className="btn-delete" onClick={() => onDelete(t.id)}>🗑️</button></td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

// ============ COMMITS ============
function CommitsTab({ commits, developers, tasks, form, setForm, onCreate, onDelete }) {
  return (
    <div className="crud-section">
      <h2>➕ Добавить коммит</h2>
      <div className="form-row">
        <input placeholder="Хеш" value={form.commitHash} onChange={e => setForm({...form, commitHash: e.target.value})} />
        <input placeholder="Сообщение" value={form.message} onChange={e => setForm({...form, message: e.target.value})} />
        <input type="datetime-local" value={form.commitDate} onChange={e => setForm({...form, commitDate: e.target.value})} />
        <input type="number" placeholder="+строк" value={form.linesAdded} onChange={e => setForm({...form, linesAdded: +e.target.value})} />
        <input type="number" placeholder="-строк" value={form.linesRemoved} onChange={e => setForm({...form, linesRemoved: +e.target.value})} />
        <input type="number" placeholder="Файлов" value={form.filesChanged} onChange={e => setForm({...form, filesChanged: +e.target.value})} />
        <select value={form.developerId} onChange={e => setForm({...form, developerId: e.target.value})}>
          <option value="">Разработчик</option>{developers.map(d => <option key={d.id} value={d.id}>{d.name}</option>)}
        </select>
        <select value={form.taskId} onChange={e => setForm({...form, taskId: e.target.value})}>
          <option value="">Задача</option>{tasks.map(t => <option key={t.id} value={t.id}>{t.title}</option>)}
        </select>
        <button className="btn-create" onClick={onCreate}>Создать</button>
      </div>
      <table className="data-table">
        <thead><tr><th>ID</th><th>Хеш</th><th>Сообщение</th><th>+/-</th><th>Файлы</th><th>Разработчик</th><th>Задача</th><th>Действия</th></tr></thead>
        <tbody>
          {commits.map(c => (
            <tr key={c.id}>
              <td>{c.id}</td><td><code>{c.commitHash?.substring(0, 8)}</code></td>
              <td>{c.message}</td><td>+{c.linesAdded}/-{c.linesRemoved}</td>
              <td>{c.filesChanged}</td><td>{c.developerId}</td><td>{c.taskId}</td>
              <td><button className="btn-delete" onClick={() => onDelete(c.id)}>🗑️</button></td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

// ============ TIME ENTRIES ============
function TimeTab({ entries, developers, tasks, form, setForm, onCreate, onDelete }) {
  return (
    <div className="crud-section">
      <h2>➕ Добавить запись времени</h2>
      <div className="form-row">
        <input type="number" placeholder="Часов" value={form.hoursSpent} onChange={e => setForm({...form, hoursSpent: +e.target.value})} />
        <input type="date" value={form.entryDate} onChange={e => setForm({...form, entryDate: e.target.value})} />
        <input placeholder="Описание" value={form.description} onChange={e => setForm({...form, description: e.target.value})} />
        <select value={form.developerId} onChange={e => setForm({...form, developerId: e.target.value})}>
          <option value="">Разработчик</option>{developers.map(d => <option key={d.id} value={d.id}>{d.name}</option>)}
        </select>
        <select value={form.taskId} onChange={e => setForm({...form, taskId: e.target.value})}>
          <option value="">Задача</option>{tasks.map(t => <option key={t.id} value={t.id}>{t.title}</option>)}
        </select>
        <button className="btn-create" onClick={onCreate}>Создать</button>
      </div>
      <table className="data-table">
        <thead><tr><th>ID</th><th>Часов</th><th>Дата</th><th>Описание</th><th>Разработчик</th><th>Задача</th><th>Действия</th></tr></thead>
        <tbody>
          {entries.map(e => (
            <tr key={e.id}>
              <td>{e.id}</td><td>{e.hoursSpent}</td><td>{e.entryDate}</td>
              <td>{e.description}</td><td>{e.developerId}</td><td>{e.taskId}</td>
              <td><button className="btn-delete" onClick={() => onDelete(e.id)}>🗑️</button></td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default App;