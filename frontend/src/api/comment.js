import request from './request'

export function getComments(articleId) {
  return request.get(`/articles/${articleId}/comments`)
}

export function addComment(data) {
  return request.post('/comments', data)
}

export function deleteComment(id) {
  return request.delete(`/admin/comments/${id}`)
}
