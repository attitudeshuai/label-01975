import request from '@/utils/request'

export function getAttendanceList(params) {
  return request.get('/attendance/list', { params })
}

export function createAttendance(data) {
  return request.post('/attendance', data)
}

export function createAttendanceBatch(data) {
  return request.post('/attendance/batch', data)
}

export function getAttendanceStatistics(params) {
  return request.get('/attendance/statistics', { params })
}
