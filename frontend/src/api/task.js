import request from '../utils/request'

export const getTasks = () => request.get('/tasks')
export const getTask = (id) => request.get(`/tasks/${id}`)
export const updateTaskStatus = (id, data) => request.put(`/tasks/${id}/status`, data)
export const reassignTask = (id, data) => request.put(`/tasks/${id}/reassign`, data)
export const getTasksByAssignee = (assigneeId) => request.get(`/tasks/assignee/${assigneeId}`)
export const getOverdueTasks = () => request.get('/tasks/overdue')
export const generateRenewalTasks = () => request.post('/tasks/generate-renewal')
