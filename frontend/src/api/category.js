import request from './request'

export function getCategories() {
  return request.get('/categories')
}

export function saveCategory(data) {
  return request.post('/admin/categories', data)
}

export function deleteCategory(id) {
  return request.delete(`/admin/categories/${id}`)
}
