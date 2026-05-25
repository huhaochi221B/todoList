// API base URL - dev mode uses proxy, prod uses full URL
export const API_BASE_URL = '/api'

export const REQUEST_TIMEOUT = 15000
export const POLL_INTERVAL = 3000
export const POLL_MAX_ATTEMPTS = 60

export const TASK_STATUS = {
  PENDING:     { label: 'Pending',     color: '#F6C12C' },
  IN_PROGRESS: { label: 'In Progress', color: '#5B8DEF' },
  COMPLETED:   { label: 'Completed',   color: '#52C41A' },
  CANCELLED:   { label: 'Cancelled',   color: '#999999' }
}

export const PRIORITY = {
  LOW:    { label: 'Low',    color: '#A0C4A8' },
  MEDIUM: { label: 'Medium', color: '#F6C12C' },
  HIGH:   { label: 'High',   color: '#E0793C' },
  URGENT: { label: 'Urgent', color: '#B22A2A' }
}

export const PLAN_STATUS = {
  DRAFT:      { label: 'Draft',      color: '#999999' },
  GENERATING: { label: 'Generating', color: '#F6C12C' },
  COMPLETED:  { label: 'Completed',  color: '#52C41A' },
  FAILED:     { label: 'Failed',     color: '#B22A2A' }
}

export const REMINDER_STATUS = {
  PENDING:   { label: 'Pending',   color: '#F6C12C' },
  SENT:      { label: 'Sent',      color: '#52C41A' },
  CANCELLED: { label: 'Cancelled', color: '#999999' },
  FAILED:    { label: 'Failed',    color: '#B22A2A' }
}

export const DIFFICULTY_LEVELS = ['BEGINNER', 'INTERMEDIATE', 'ADVANCED']

export const ERROR_MESSAGES = {
  1001: 'Authentication required',
  1002: 'Token has expired',
  1003: 'Token has been revoked',
  1004: 'Invalid username or password',
  1005: 'Username already exists',
  1006: 'Email already registered',
  2001: 'Validation failed',
  2002: 'Invalid parameter',
  3001: 'Resource not found',
  3002: 'Task not found',
  3003: 'Plan not found',
  3004: 'Reminder not found',
  3005: 'User not found',
  4003: 'Reminder time must be in the future',
  5001: 'AI service error',
  5002: 'Failed to parse AI response',
  6001: 'Internal server error',
  6002: 'Rate limit exceeded'
}
