import api from './index'

export const listUsers = (params) => api.get('/admin/users', { params })
export const setUserStatus = (id, enabled) => api.put(`/admin/users/${id}/status`, { enabled })
export const setUserRole = (id, role) => api.put(`/admin/users/${id}/role`, { role })
export const deleteUser = (id) => api.delete(`/admin/users/${id}`)
