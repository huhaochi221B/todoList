import request from './request'

export const planAPI = {
  create(data) {
    return request({ url: '/plans', method: 'POST', data })
  },
  list(params) {
    return request({ url: '/plans', method: 'GET', data: params })
  },
  getById(id) {
    return request({ url: '/plans/' + id, method: 'GET' })
  },
  update(id, data) {
    return request({ url: '/plans/' + id, method: 'PUT', data })
  },
  delete(id, deleteTasks) {
    return request({ url: '/plans/' + id, method: 'DELETE', data: { deleteTasks } })
  },
  getTasks(id) {
    return request({ url: '/plans/' + id + '/tasks', method: 'GET' })
  }
}
