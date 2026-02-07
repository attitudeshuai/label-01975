import request from '@/utils/request'

export function getClassList(params) {
  return request.get('/class/list', { params })
}

export function getClassById(id) {
  return request.get(`/class/${id}`)
}

export function createClass(data) {
  return request.post('/class', data)
}

export function updateClass(id, data) {
  return request.put(`/class/${id}`, data)
}

export function deleteClass(id) {
  return request.delete(`/class/${id}`)
}

export function getAllClasses() {
  return request.get('/class/all')
}
