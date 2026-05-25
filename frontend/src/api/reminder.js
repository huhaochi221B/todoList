import request from './request'

export const reminderAPI = {
  create(data) {
    return request({ url: '/reminders', method: 'POST', data })
  },
  list(taskId, status) {
    return request({ url: '/reminders', method: 'GET', data: { taskId, status } })
  },
  getById(id) {
    return request({ url: '/reminders/' + id, method: 'GET' })
  },
  update(id, data) {
    return request({ url: '/reminders/' + id, method: 'PUT', data })
  },
  delete(id) {
    return request({ url: '/reminders/' + id, method: 'DELETE' })
  },
  cancel(id) {
    return request({ url: '/reminders/' + id + '/cancel', method: 'PATCH' })
  }
}
