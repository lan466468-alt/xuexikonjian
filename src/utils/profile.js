const USER_AVATAR_KEY_PREFIX = 'secondstore-user-avatar-'

export function getUserAvatar(userId) {
  if (!userId) {
    return ''
  }
  return window.localStorage.getItem(`${USER_AVATAR_KEY_PREFIX}${userId}`) || ''
}

export function saveUserAvatar(userId, value) {
  if (!userId) {
    return
  }
  if (!value) {
    window.localStorage.removeItem(`${USER_AVATAR_KEY_PREFIX}${userId}`)
    return
  }
  window.localStorage.setItem(`${USER_AVATAR_KEY_PREFIX}${userId}`, value)
}

export function resolveImageUrl(value, host) {
  if (!value) {
    return ''
  }
  if (value.startsWith('data:') || value.startsWith('http://') || value.startsWith('https://')) {
    return value
  }
  if (value.startsWith('/')) {
    return `${host}${value}`
  }
  return value
}

export function getUserInitial(name) {
  if (!name) {
    return '我'
  }
  return String(name).trim().slice(0, 1).toUpperCase()
}
