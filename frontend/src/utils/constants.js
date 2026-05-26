// API base URL - auto-detect: native app uses full URL, H5 dev uses proxy
const SYSTEM_INFO = uni.getSystemInfoSync()
const IS_NATIVE = SYSTEM_INFO.platform === 'android' || SYSTEM_INFO.platform === 'ios'
const API_HOST = 'http://10.138.56.244:8080'

export const API_BASE_URL = IS_NATIVE ? API_HOST + '/api' : '/api'

export const REQUEST_TIMEOUT = 15000
export const POLL_INTERVAL = 3000
export const POLL_MAX_ATTEMPTS = 60

export const TASK_STATUS = {
  PENDING:     { label: '待完成',     color: '#F6C12C' },
  IN_PROGRESS: { label: '进行中',     color: '#5B8DEF' },
  COMPLETED:   { label: '已完成',     color: '#52C41A' },
  CANCELLED:   { label: '已取消',     color: '#999999' }
}

export const PRIORITY = {
  LOW:    { label: '低',    color: '#A0C4A8' },
  MEDIUM: { label: '中',    color: '#F6C12C' },
  HIGH:   { label: '高',    color: '#E0793C' },
  URGENT: { label: '紧急',  color: '#B22A2A' }
}

export const PLAN_STATUS = {
  DRAFT:      { label: '草稿',    color: '#999999' },
  GENERATING: { label: '生成中',  color: '#F6C12C' },
  COMPLETED:  { label: '已完成',  color: '#52C41A' },
  FAILED:     { label: '失败',    color: '#B22A2A' }
}

export const REMINDER_STATUS = {
  PENDING:   { label: '待触发', color: '#F6C12C' },
  SENT:      { label: '已发送', color: '#52C41A' },
  CANCELLED: { label: '已取消', color: '#999999' },
  FAILED:    { label: '失败',   color: '#B22A2A' }
}

export const DIFFICULTY_LEVELS = ['入门', '中级', '高级']

export const ERROR_MESSAGES = {
  1001: '请先登录',
  1002: '登录已过期，请重新登录',
  1003: '登录已被注销',
  1004: '用户名或密码错误',
  1005: '用户名已存在',
  1006: '邮箱已被注册',
  2001: '数据校验失败',
  2002: '参数无效',
  3001: '资源不存在',
  3002: '任务不存在',
  3003: '计划不存在',
  3004: '提醒不存在',
  3005: '用户不存在',
  4003: '提醒时间必须在将来',
  5001: 'AI 服务异常',
  5002: 'AI 响应解析失败',
  6001: '服务器内部错误',
  6002: '请求过于频繁，请稍后再试'
}
