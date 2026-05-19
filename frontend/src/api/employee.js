import request from '../utils/request'

export const getEmployees = () => request.get('/employees')
export const getEmployee = (id) => request.get(`/employees/${id}`)
export const addEmployee = (data) => request.post('/employees', data)
export const updateEmployee = (id, data) => request.put(`/employees/${id}`, data)
export const deleteEmployee = (id) => request.delete(`/employees/${id}`)
export const getDepartments = () => request.get('/employees/departments')
export const getDepartment = (id) => request.get(`/employees/departments/${id}`)
export const addDepartment = (data) => request.post('/employees/departments', data)
