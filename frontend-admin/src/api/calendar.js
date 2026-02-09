import request from '@/utils/request'

export function getCalendarList(params) {
  return request.get('/calendar/list', { params })
}

export function getCalendarById(id) {
  return request.get(`/calendar/${id}`)
}

export function createCalendar(data) {
  return request.post('/calendar', data)
}

export function updateCalendar(id, data) {
  return request.put(`/calendar/${id}`, data)
}

export function deleteCalendar(id) {
  return request.delete(`/calendar/${id}`)
}
