import request from '@/utils/request'

export function getCourseList(params) {
  return request.get('/course/list', { params })
}

export function getCourseById(id) {
  return request.get(`/course/${id}`)
}

export function createCourse(data) {
  return request.post('/course', data)
}

export function updateCourse(id, data) {
  return request.put(`/course/${id}`, data)
}

export function deleteCourse(id) {
  return request.delete(`/course/${id}`)
}

export function getAllCourses() {
  return request.get('/course/all')
}
