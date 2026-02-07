import request from '@/utils/request'

export function getScoreList(params) {
  return request.get('/score/list', { params })
}

export function createScore(data) {
  return request.post('/score', data)
}

export function createScoreBatch(data) {
  return request.post('/score/batch', data)
}

export function updateScore(id, data) {
  return request.put(`/score/${id}`, data)
}

export function getStudentScores(studentId) {
  return request.get(`/score/student/${studentId}`)
}
