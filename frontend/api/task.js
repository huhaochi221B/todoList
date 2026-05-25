import request from './request'

export const taskAPI = {
  create(data) {
    return request({ url: '/tasks', method: 'POST', data })
  },
  list(params) {
    return request({ url: '/tasks', method: 'GET', data: params })
  },
  getById(id) {
    return request({ url: '/tasks/' + id, method: 'GET' })
  },
  update(id, data) {
    return request({ url: '/tasks/' + id, method: 'PUT', data })
  },
  delete(id) {
    return request({ url: '/tasks/' + id, method: 'DELETE' })
  },
  updateStatus(id, status) {
    return request({ url: '/tasks/' + id + '/status', method: 'PATCH', data: { status } })
  },
  getStatistics(planId) {
    return request({ url: '/tasks/statistics', method: 'GET', data: { planId } })
  },
  getToday() {
    return request({ url: '/tasks/today', method: 'GET' })
  },
  getUpcoming(days) {
    return request({ url: '/tasks/upcoming', method: 'GET', data: { days } })
  }
}
