import request from '@/utils/request'

export function getNoticeList(params) {
  return request.get('/notice/list', { params })
}

export function getNoticeById(id) {
  return request.get(`/notice/${id}`)
}

export function createNotice(data) {
  return request.post('/notice', data)
}

export function updateNotice(id, data) {
  return request.put(`/notice/${id}`, data)
}

export function deleteNotice(id) {
  return request.delete(`/notice/${id}`)
}

export function publishNotice(id) {
  return request.put(`/notice/${id}/publish`)
}
