import api from './index'

export const listPosts = (params) => api.get('/posts', { params })
export const getPost = (id) => api.get(`/posts/${id}`)
export const createPost = (data) => api.post('/posts', data)
export const updatePost = (id, data) => api.put(`/posts/${id}`, data)
export const deletePost = (id) => api.delete(`/posts/${id}`)
export const toggleLike = (id) => api.post(`/posts/${id}/like`)
export const listComments = (id) => api.get(`/posts/${id}/comments`)
export const addComment = (id, data) => api.post(`/posts/${id}/comments`, data)
export const deleteComment = (id) => api.delete(`/comments/${id}`)
export const myPosts = (params) => api.get('/me/posts', { params })
