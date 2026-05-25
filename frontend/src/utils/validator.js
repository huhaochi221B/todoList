export function required(val, label) {
  if (!val || (typeof val === 'string' && !val.trim())) {
    return label + ' is required'
  }
  return ''
}

export function minLength(min) {
  return (val, label) => {
    if (!val || val.length < min) {
      return label + ' must be at least ' + min + ' characters'
    }
    return ''
  }
}

export function maxLength(max) {
  return (val, label) => {
    if (val && val.length > max) {
      return label + ' must be at most ' + max + ' characters'
    }
    return ''
  }
}

export function isEmail(val) {
  if (!val) return 'Email is required'
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(val)) {
    return 'Invalid email format'
  }
  return ''
}

export function isNumber(val, label) {
  if (val && isNaN(Number(val))) {
    return label + ' must be a number'
  }
  return ''
}

export function validate(data, rules) {
  const errors = {}
  for (const [field, fieldRules] of Object.entries(rules)) {
    for (const rule of fieldRules) {
      const error = typeof rule === 'function'
        ? rule(data[field], field)
        : rule(data[field])
      if (error) {
        errors[field] = error
        break
      }
    }
  }
  return errors
}
