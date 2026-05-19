import request from '../utils/request'

export const getBusinesses = () => request.get('/businesses')
export const getBusiness = (id) => request.get(`/businesses/${id}`)
export const addBusiness = (data) => request.post('/businesses', data)
export const updateBusiness = (id, data) => request.put(`/businesses/${id}`, data)
export const deleteBusiness = (id) => request.delete(`/businesses/${id}`)
export const checkCompliance = (id) => request.get(`/businesses/${id}/compliance`)
export const applyBusiness = (id, data) => request.post(`/businesses/${id}/apply`, data)
export const getApplications = () => request.get('/businesses/applications')
