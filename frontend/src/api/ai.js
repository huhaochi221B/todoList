import request from './request'

export const aiAPI = {
  generatePlan(data) {
    return request({ url: '/ai/generate-plan', method: 'POST', data })
  },
  getStatus(planId) {
    return request({ url: '/ai/generation-status/' + planId, method: 'GET' })
  },
  regeneratePlan(data) {
    return request({ url: '/ai/regenerate-plan', method: 'POST', data })
  },
  suggestTasks(data) {
    return request({ url: '/ai/suggest-tasks', method: 'POST', data })
  }
}
