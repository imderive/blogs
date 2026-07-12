import request from './request'

// 前台-文章列表
export function getArticles(params) {
  return request.get('/articles', { params })
}

// 前台-文章详情
export function getArticle(id) {
  return request.get(`/articles/${id}`)
}

// 前台-归档列表
export function getArchive() {
  return request.get('/articles/archive')
}

// 前台-热门文章
export function getHotArticles() {
  return request.get('/articles/hot')
}

// 后台-文章列表(含草稿)
export function getAdminArticles(params) {
  return request.get('/admin/articles', { params })
}

// 后台-新增/编辑文章
export function saveArticle(data) {
  return request.post('/admin/articles', data)
}

// 后台-删除文章
export function deleteArticle(id) {
  return request.delete(`/admin/articles/${id}`)
}
