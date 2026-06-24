import request from './request'

export function generatePlan(jdId) {
  return request.post(`/plan/generate/${jdId}`)
}

export function getPlanList() {
  return request.get('/plan/list')
}

export function updatePlanStatus(id, status) {
  return request.put(`/plan/${id}/status`, null, { params: { status } })
}

export function deletePlan(id) {
  return request.delete(`/plan/${id}`)
}
