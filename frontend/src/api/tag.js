import request from './request'

export function getTags() {
  return request.get('/tags')
}

export function saveTag(data) {
  return request.post('/admin/tags', data)
}

export function deleteTag(id) {
  return request.delete(`/admin/tags/${id}`)
}
