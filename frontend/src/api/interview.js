import request from './request'

export function startInterview(jdId) {
  return request.post(`/interview/start/${jdId}`)
}

export function sendAnswer(sessionId, answer) {
  return request.post(`/interview/${sessionId}/answer`, { answer })
}
