import dayjs from 'dayjs'

export function formatDate(date, format = 'YYYY-MM-DD') {
  if (!date) return ''
  return dayjs(date).format(format)
}

export function formatDateTime(date, format = 'YYYY-MM-DD HH:mm') {
  if (!date) return ''
  return dayjs(date).format(format)
}

export function formatRelative(date) {
  if (!date) return ''
  const d = dayjs(date)
  const now = dayjs()

  if (d.isSame(now, 'day')) {
    return 'Today ' + d.format('HH:mm')
  }
  if (d.isSame(now.add(1, 'day'), 'day')) {
    return 'Tomorrow ' + d.format('HH:mm')
  }
  if (d.isSame(now, 'week')) {
    return d.format('ddd HH:mm')
  }

  return d.format('MM/DD HH:mm')
}

export function timeAgo(date) {
  if (!date) return ''
  const d = dayjs(date)
  const now = dayjs()
  const diff = now.diff(d, 'minute')

  if (diff < 1) return 'just now'
  if (diff < 60) return diff + 'm ago'
  if (diff < 1440) return Math.floor(diff / 60) + 'h ago'
  if (diff < 43200) return Math.floor(diff / 1440) + 'd ago'
  return d.format('MM-DD')
}

export function now() {
  return dayjs().format('YYYY-MM-DD HH:mm:ss')
}
