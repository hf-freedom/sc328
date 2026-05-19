import request from '../utils/request'

export const getCertificates = () => request.get('/certificates')
export const getCertificate = (id) => request.get(`/certificates/${id}`)
export const addCertificate = (data) => request.post('/certificates', data)
export const updateCertificate = (id, data) => request.put(`/certificates/${id}`, data)
export const deleteCertificate = (id) => request.delete(`/certificates/${id}`)
export const getExpiringCertificates = (days) => request.get(`/certificates/expiring/${days}`)
export const getExpiredCertificates = () => request.get('/certificates/expired')
export const getCertificateHistory = (id) => request.get(`/certificates/${id}/history`)
