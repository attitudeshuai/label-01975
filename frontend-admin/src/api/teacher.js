import request from '@/utils/request'

export function getTeacherList(params) {
  return request.get('/teacher/list', { params })
}

export function getTeacherById(id) {
  return request.get(`/teacher/${id}`)
}

export function createTeacher(data) {
  return request.post('/teacher', data)
}

export function updateTeacher(id, data) {
  return request.put(`/teacher/${id}`, data)
}

export function deleteTeacher(id) {
  return request.delete(`/teacher/${id}`)
}

export function getAllTeachers() {
  return request.get('/teacher/all')
}
