// 学习计划日期工具：日期格式化与相对日期标签（今天 / 明天 / 昨天）
const WEEKDAYS = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']

export function toDateString(date = new Date()) {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

export function parseDate(dateStr) {
  const [year, month, day] = dateStr.split('-').map(Number)
  return new Date(year, month - 1, day)
}

export function offsetDateString(offset, base = new Date()) {
  const date = new Date(base.getFullYear(), base.getMonth(), base.getDate())
  date.setDate(date.getDate() + offset)
  return toDateString(date)
}

export function formatDateLabel(dateStr, baseStr = toDateString()) {
  const date = parseDate(dateStr)
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const weekday = WEEKDAYS[date.getDay()]
  const diffDays = Math.round((parseDate(dateStr) - parseDate(baseStr)) / 86400000)
  let relative = ''
  if (diffDays === 0) {
    relative = '今天'
  } else if (diffDays === 1) {
    relative = '明天'
  } else if (diffDays === -1) {
    relative = '昨天'
  }
  return relative ? `${relative} · ${month}-${day} ${weekday}` : `${month}-${day} ${weekday}`
}

export function formatTodayTitle(baseStr = toDateString()) {
  const date = parseDate(baseStr)
  return `${date.getFullYear()} 年 ${date.getMonth() + 1} 月 ${date.getDate()} 日 · ${WEEKDAYS[date.getDay()]}`
}
