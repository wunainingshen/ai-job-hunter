import request from './request'

export function analyzeJD(data) {
  return request.post('/jd/analyze', data)
}

export function getJDHistory() {
  return request.get('/jd/history')
}

export function getJDDetail(id) {
  return request.get(`/jd/${id}`)
}

export function deleteJD(id) {
  return request.delete(`/jd/${id}`)
}
