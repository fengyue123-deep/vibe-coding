// 习题枚举：与后端 question_type / difficulty 注释保持一致
export const QUESTION_TYPES = [
  { value: 1, label: '单选题', tag: 'primary' },
  { value: 2, label: '多选题', tag: 'success' },
  { value: 3, label: '判断题', tag: 'warning' },
  { value: 4, label: '简答题', tag: 'info' }
]

export const DIFFICULTIES = [
  { value: 1, label: '简单', tag: 'success' },
  { value: 2, label: '中等', tag: 'warning' },
  { value: 3, label: '困难', tag: 'danger' }
]

function findItem(list, value) {
  return list.find((item) => item.value === value)
}

export function questionTypeLabel(value) {
  return findItem(QUESTION_TYPES, value)?.label || '-'
}

export function questionTypeTag(value) {
  return findItem(QUESTION_TYPES, value)?.tag || 'info'
}

export function difficultyLabel(value) {
  return findItem(DIFFICULTIES, value)?.label || '-'
}

export function difficultyTag(value) {
  return findItem(DIFFICULTIES, value)?.tag || 'info'
}
