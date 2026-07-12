import request from './request'

// 登录
export function login(data) {
  return request.post('/admin/login', data)
}

// 获取管理员信息
export function getInfo() {
  return request.get('/admin/info')
}

// 仪表盘
export function getDashboard() {
  return request.get('/admin/dashboard')
}

// 上传图片
export function uploadImage(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/admin/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
