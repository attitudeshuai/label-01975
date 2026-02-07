import request from '@/utils/request'

export function getScheduleByClass(classId, semester) {
  return request.get(`/schedule/class/${classId}`, { params: { semester } })
}

export function createSchedule(data) {
  return request.post('/schedule', data)
}

export function updateSchedule(id, data) {
  return request.put(`/schedule/${id}`, data)
}

export function deleteSchedule(id) {
  return request.delete(`/schedule/${id}`)
}
