import request from './request'

export const authApi = {
  login: (data) => request.post('/auth/login', data),
  register: (data) => request.post('/auth/register', data),
  me: () => request.get('/auth/me')
}

export const profileApi = {
  get: () => request.get('/profile'),
  save: (data) => request.put('/profile', data),
  weightTrend: () => request.get('/profile/weight-trend')
}

export const ingredientApi = {
  page: (params) => request.get('/ingredients', { params }),
  all: () => request.get('/ingredients/all'),
  save: (data) => request.post('/ingredients', data),
  update: (data) => request.put('/ingredients', data),
  remove: (id) => request.delete(`/ingredients/${id}`)
}

export const recipeApi = {
  page: (params) => request.get('/recipes', { params }),
  detail: (id) => request.get(`/recipes/${id}`),
  save: (data) => request.post('/recipes', data),
  update: (data) => request.put('/recipes', data),
  remove: (id) => request.delete(`/recipes/${id}`),
  tags: () => request.get('/recipes/tags/all')
}

export const recordApi = {
  page: (params) => request.get('/records', { params }),
  summary: (params) => request.get('/records/summary', { params }),
  save: (data) => request.post('/records', data),
  remove: (id) => request.delete(`/records/${id}`)
}

export const planApi = {
  generate: (data) => request.post('/plans/generate', data),
  list: () => request.get('/plans'),
  detail: (id) => request.get(`/plans/${id}`),
  toggle: (id) => request.put(`/plans/items/${id}/done`),
  remove: (id) => request.delete(`/plans/${id}`)
}

export const statsApi = {
  dashboard: () => request.get('/stats/dashboard')
}

export const adminApi = {
  users: (params) => request.get('/admin/users', { params }),
  status: (id, status) => request.put(`/admin/users/${id}/status`, { status }),
  password: (id, password) => request.put(`/admin/users/${id}/password`, { password }),
  role: (id, role) => request.put(`/admin/users/${id}/role`, { role })
}
