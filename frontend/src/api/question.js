import request from './request'

export function getQuestions(params) {
  return request.get('/question/list', { params })
}

export function getQuestionDetail(id) {
  return request.get(`/question/${id}`)
}

export function submitAnswer(data) {
  return request.post('/question/answer', data)
}

export function toggleCollect(id) {
  return request.post(`/question/${id}/collect`)
}

export function getCollectedQuestions() {
  return request.get('/question/collected')
}

export function getWrongQuestions() {
  return request.get('/question/wrong')
}

export function getCategories() {
  return request.get('/question/categories')
}

export function getRecommendedQuestions(limit = 10) {
  return request.get('/question/recommended', { params: { limit } })
}
