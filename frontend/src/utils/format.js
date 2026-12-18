import dayjs from 'dayjs'

export const fmtDateTime = (value, pattern = 'YYYY-MM-DD HH:mm') =>
  value ? dayjs(value).format(pattern) : '—'

export const fmtDate = (value) => (value ? dayjs(value).format('YYYY-MM-DD') : '—')

export const fmtShort = (value) => (value ? dayjs(value).format('MM-DD HH:mm') : '—')

export const money = (value) => `¥${Number(value || 0).toFixed(2)}`

export const moneyInt = (value) => `¥${Number(value || 0).toFixed(0)}`

export const daysBetween = (start, end) => {
  if (!start || !end) return 0
  return dayjs(end).diff(dayjs(start), 'day') + 1
}

export const ageText = (birthday) => {
  if (!birthday) return ''
  const years = dayjs().diff(dayjs(birthday), 'year')
  return years <= 0 ? '不到 1 岁' : `${years} 岁`
}
