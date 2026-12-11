import type { Assignee } from '@/types'

/** Подпись исполнителя: «имя фамилия», иначе username. */
export const assigneeLabel = (assignee: Assignee) =>
  [assignee.name, assignee.surname].filter(Boolean).join(' ') || assignee.username

/** Дата и время в локали браузера; пустое значение остаётся пустым. */
export const formatDate = (value?: string) => (value ? new Date(value).toLocaleString() : '')

/** Первые слова текста с «...», если он длиннее; пустой текст остаётся пустым. */
export const preview = (value?: string, words = 4) => {
  const parts = value?.trim().split(/\s+/) ?? []
  if (!parts[0]) return ''
  return parts.length > words ? `${parts.slice(0, words).join(' ')}...` : parts.join(' ')
}
