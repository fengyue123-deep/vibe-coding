// 试卷枚举：与后端 paper_info.paper_type 注释保持一致
export const PAPER_TYPES = [
  { value: 1, label: '课后习题', tag: 'success' },
  { value: 2, label: '考试试卷', tag: 'warning' }
]

function findItem(list, value) {
  return list.find((item) => item.value === value)
}

export function paperTypeLabel(value) {
  return findItem(PAPER_TYPES, value)?.label || '-'
}

export function paperTypeTag(value) {
  return findItem(PAPER_TYPES, value)?.tag || 'info'
}

// 大题序号：0 -> 一、1 -> 二、…
const CHINESE_NUMBERS = ['一', '二', '三', '四', '五', '六', '七', '八', '九', '十']

export function groupIndexLabel(index) {
  if (index < CHINESE_NUMBERS.length) {
    return CHINESE_NUMBERS[index]
  }
  return String(index + 1)
}

// 分值展示：去掉无意义的小数位（5.00 -> 5，2.50 -> 2.5）
export function formatScore(value) {
  const num = Number(value || 0)
  if (Number.isNaN(num)) return '0'
  return String(Math.round(num * 100) / 100)
}
